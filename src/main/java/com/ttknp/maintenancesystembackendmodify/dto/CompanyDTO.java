package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyDTO extends ModelJdbcExecuteHelper<Company> {

    private static final Logger log = LoggerFactory.getLogger(CompanyDTO.class);

    @Override
    public List<Company> findAll() {
        return jdbcSelectExecute.selectAll(Company.class);
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    public List<Long> findAllOnlyCid() {
        return jdbcSelectExecute.selectAllOnlyColumn(Company.class, Long.class,"cid");
    }

    @Override
    public <U> Company findOneIncludeRelation(U pk) {
        return null;
    }

    @Override
    public <U> Company findOneByPk(U pk) {
        return jdbcSelectExecute.selectOne(Company.class,"cid",pk);
    }

    @Override
    public Integer saveModel(Company model) {
        try {
            return jdbcUpdateExecute.insertOne(Company.class,model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    @Override
    public Integer editModelByPk(Company model) {
        try {
            return jdbcUpdateExecute.updateOne(Company.class,model,"cid");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    @Override
    public <U> Integer removeModelByPk(U pk) {
        int affectedRows = jdbcSelectExecute.selectCount(InvoiceDetail.class,"cid",pk);
        if(affectedRows > 0){
            affectedRows = jdbcUpdateExecute.deleteOne(InvoiceDetail.class, "cid", pk);
            log.debug("invoice detail rows removed {} " , affectedRows);
        }
        affectedRows = jdbcUpdateExecute.deleteOne(Company.class,"cid",pk);
        return affectedRows;
    }
}
