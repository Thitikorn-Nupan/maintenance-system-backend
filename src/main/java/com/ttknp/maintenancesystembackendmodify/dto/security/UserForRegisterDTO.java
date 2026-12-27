package com.ttknp.maintenancesystembackendmodify.dto.security;

import com.ttknp.maintenancesystembackendmodify.configuration.jwt.JwtAuthenticateTokenConfiguration;
import com.ttknp.maintenancesystembackendmodify.entities.security.JwtResponse;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserForRegister;
import com.ttknp.maintenancesystembackendmodify.entities.security.UserUpdateForRegister;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import com.ttknp.maintenancesystembackendmodify.services.jwt.JwtService;
import io.jsonwebtoken.JwtBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserForRegisterDTO  extends ModelJdbcExecuteHelper<UserForRegister> {

    private static final Logger log = LoggerFactory.getLogger(UserForRegisterDTO.class);
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserForRegisterDTO(@Qualifier("bcryptEncoder") PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public JwtResponse login(UserForRegister user)  {
        if (jdbcSelectExecute.selectCount(UserForRegister.class,"email",user.getEmail()) > 0){

            UserForRegister userRegister = jdbcSelectExecute.selectOne(UserForRegister.class,"email",user.getEmail());

            if(passwordEncoder.matches(user.getPassword(),userRegister.getPassword())) {

                JwtResponse jwtResponse = new JwtResponse();
                JwtBuilder jwtBuilder = jwtService.generateToken(null, userRegister);
                jwtResponse.setToken(jwtBuilder.compact());
                // ***
                SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticateTokenConfiguration(userRegister,userRegister,null,jwtBuilder.compact()));
                return jwtResponse;

            }
            Exception exception = new  RuntimeException("Password didn't match");
            throw new ContentNotAllowed(exception);
        }
        Exception exception = new  RuntimeException("Email don't exist");
        throw new ContentNotAllowed(exception);
    }

    @Override
    public List<UserForRegister> findAll() {
        return List.of();
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> UserForRegister findOneIncludeRelation(U pk) {
        return null;
    }

    @Override
    public <U> UserForRegister findOneByPk(U pk) {
        UserForRegister userForRegister = jdbcSelectExecute.selectOne(UserForRegister.class,"id",pk);
        userForRegister.setPassword(null);
        return userForRegister;
    }

    @Override
    public Integer saveModel(UserForRegister model) {
        if (jdbcSelectExecute.selectCount(UserForRegister.class,"email",model.getEmail()) == 0) {
            try {
                model.setPassword(passwordEncoder.encode(model.getPassword())); // encode password before save
                return jdbcUpdateExecute.insertOne(UserForRegister.class,model);
            }  catch (Exception exception) {
                throw new ContentNotAllowed(exception);
            }
        }
        Exception exception = new  RuntimeException("Email already exist");
        throw new ContentNotAllowed(exception);
    }

    @Override
    public Integer editModelByPk(UserForRegister model) {

        return 0;
    }

    public Integer editUserForRegister(UserUpdateForRegister model) {
        if (jdbcSelectExecute.selectCount(UserForRegister.class,"email",model.getEmail()) > 0) { //  *** search
            UserForRegister userRegister = jdbcSelectExecute.selectOne(UserForRegister.class,"email",model.getEmail());
            if ( passwordEncoder.matches(model.getOldPassword(),userRegister.getPassword())) {  //  *** check password
                // set new name and password
                userRegister.setFullname(model.getFullname());
                userRegister.setPassword(passwordEncoder.encode(model.getPassword()));
                try {
                    return  jdbcUpdateExecute.updateOne(UserForRegister.class,userRegister,"id");
                } catch (Exception exception) {
                    throw new ContentNotAllowed(exception);
                }
            }
            Exception exception = new  RuntimeException("Password didn't match");
            throw new ContentNotAllowed(exception);

        }
        Exception exception = new  RuntimeException("Email don't exist");
        throw new ContentNotAllowed(exception);
    }

    @Override
    public <U> Integer removeModelByPk(U pk) {
        return 0;
    }
}
