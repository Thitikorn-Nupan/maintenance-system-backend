package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.configuration.jwt.JwtAuthenticateTokenConfiguration;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.User;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserUpdateForRegister;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import com.ttknp.maintenancesystembackendmodify.services.jwt.JwtService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class UserDTO extends ModelJdbcExecuteHelper<User> {

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserDTO(@Qualifier("bcryptEncoder") PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public JwtResponse login(User user) {
        User found = findOneByEmail(user.getEmail());
        // Somebody without a password has no login yet
        if (user.getPassword() == null || found.getPassword() == null || !passwordEncoder.matches(user.getPassword(), found.getPassword())) {
            throw notAllowed("Password didn't match");
        }
        String token = jwtService.generateToken(null, found).compact();
        JwtResponse jwtResponse = new JwtResponse();
        jwtResponse.setToken(token);
        // ***
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticateTokenConfiguration(found, found, null, token));
        return jwtResponse;
    }

    /** Anybody may call this, so only the name and the login are taken over. An admin fills in the room */
    public Integer signUp(User model) {
        User user = new User();
        user.setFullname(model.getFullname());
        user.setEmail(blankToNull(model.getEmail()));
        user.setPassword(blankToNull(model.getPassword()));
        if (user.getEmail() == null || user.getPassword() == null) {
            throw notAllowed("Email and password are required");
        }
        if (jdbcSelectExecute.selectCount(User.class, "email", user.getEmail()) > 0) {
            throw notAllowed("Email already exist");
        }
        return saveModel(user);
    }

    /** Changes the own name and password, which takes the old password */
    public Integer editOwnAccount(UserUpdateForRegister model) {
        User user = findOneByEmail(model.getEmail());
        if (!passwordEncoder.matches(model.getOldPassword(), user.getPassword())) {
            throw notAllowed("Password didn't match");
        }
        user.setFullname(model.getFullname());
        user.setPassword(passwordEncoder.encode(model.getPassword()));
        return update(user);
    }

    /** Newest first */
    @Override
    public List<User> findAll() {
        List<User> users = jdbcSelectExecute.selectAll(User.class);
        users.sort(Comparator.comparing(User::getId).reversed());
        return users;
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> User findOneIncludeRelation(U pk) {
        return null;
    }

    @Override
    public <U> User findOneByPk(U pk) {
        return jdbcSelectExecute.selectOne(User.class, "id", pk);
    }

    @Override
    public Integer saveModel(User model) {
        cleanUp(model);
        if (model.getPassword() != null) {
            model.setPassword(encodeNew(model.getPassword()));
        }
        try {
            return jdbcUpdateExecute.insertOne(User.class, model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Without a password the current one stays */
    @Override
    public Integer editModelByPk(User model) {
        if (jdbcSelectExecute.selectCount(User.class, "id", model.getId()) == 0) {
            return 0;
        }
        User current = findOneByPk(model.getId());
        cleanUp(model);
        if (isAdmin(current) && model.getEmail() == null) {
            throw notAllowed("An administrator needs an email to log in");
        }
        model.setPassword(model.getPassword() == null ? current.getPassword() : encodeNew(model.getPassword()));
        return update(model);
    }

    /** Removes the invoices of the user too */
    @Override
    @Transactional
    public <U> Integer removeModelByPk(U pk) {
        if (jdbcSelectExecute.selectCount(User.class, "id", pk) == 0) {
            return 0;
        }
        if (isAdmin(findOneByPk(pk))) {
            throw notAllowed("An administrator can not be deleted");
        }
        jdbcSelectExecute.selectAllOnlyColumn(InvoiceDetail.class, Long.class, "iv_id", "uid", pk)
                .forEach(ivId -> jdbcUpdateExecute.deleteOne(Invoice.class, "iv_id", ivId));
        jdbcUpdateExecute.deleteOne(InvoiceDetail.class, "uid", pk);
        return jdbcUpdateExecute.deleteOne(User.class, "id", pk);
    }

    private User findOneByEmail(String email) {
        if (jdbcSelectExecute.selectCount(User.class, "email", email) == 0) {
            throw notAllowed("Email don't exist");
        }
        return jdbcSelectExecute.selectOne(User.class, "email", email);
    }

    private Integer update(User user) {
        try {
            return jdbcUpdateExecute.updateOne(User.class, user, "id");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    private String encodeNew(String password) {
        if (password.length() < 8) {
            throw notAllowed("The password needs at least 8 characters");
        }
        return passwordEncoder.encode(password);
    }

    // Email and phone are unique, and only null may occur more than once
    private static void cleanUp(User user) {
        user.setEmail(blankToNull(user.getEmail()));
        user.setPassword(blankToNull(user.getPassword()));
        user.setPhone(blankToNull(user.getPhone()));
        user.setGender(blankToNull(user.getGender()));
        user.setRoomNumber(blankToNull(user.getRoomNumber()));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private static boolean isAdmin(User user) {
        return "admin".equals(user.getAuthorities());
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

}
