package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.SocialAccount;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.select.JdbcSelectExecute;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.update.JdbcUpdateExecute;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Which LINE and Google accounts belong to which user */
@Service
public class SocialAccountDTO {

    private final JdbcSelectExecute jdbcSelectExecute;
    private final JdbcUpdateExecute jdbcUpdateExecute;

    public SocialAccountDTO(JdbcSelectExecute jdbcSelectExecute, JdbcUpdateExecute jdbcUpdateExecute) {
        this.jdbcSelectExecute = jdbcSelectExecute;
        this.jdbcUpdateExecute = jdbcUpdateExecute;
    }

    /** The providers of every user who has any */
    public Map<Long, List<String>> findAllProviders() {
        return jdbcSelectExecute.selectAll(SocialAccount.class).stream()
                .collect(Collectors.groupingBy(SocialAccount::getUid, Collectors.mapping(SocialAccount::getProvider, Collectors.toList())));
    }

    public List<String> findProvidersOf(Long uid) {
        return findOf(uid).stream().map(SocialAccount::getProvider).toList();
    }

    /** The id of the user, or null when nobody has this account */
    public Long findUid(String provider, String subject) {
        return jdbcSelectExecute.selectAllWhere(SocialAccount.class, "subject", subject).stream()
                .filter(account -> account.getProvider().equals(provider))
                .map(SocialAccount::getUid).findFirst().orElse(null);
    }

    public void add(Long uid, String provider, String subject) {
        if (findProvidersOf(uid).contains(provider)) {
            throw new ContentNotAllowed(new RuntimeException("This account already has another one connected. Disconnect that one first"));
        }
        try {
            jdbcUpdateExecute.insertOne(SocialAccount.class, new SocialAccount(uid, provider, subject));
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    public void remove(Long uid, String provider) {
        findOf(uid).stream().filter(account -> account.getProvider().equals(provider))
                .forEach(account -> jdbcUpdateExecute.deleteOne(SocialAccount.class, "id", account.getId()));
    }

    public void removeAll(Long uid) {
        jdbcUpdateExecute.deleteOne(SocialAccount.class, "uid", uid);
    }

    private List<SocialAccount> findOf(Long uid) {
        return jdbcSelectExecute.selectAllWhere(SocialAccount.class, "uid", uid);
    }

}
