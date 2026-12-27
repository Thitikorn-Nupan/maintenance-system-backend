package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProblemDTO extends ModelJdbcExecuteHelper<Problem> {


    @Override
    public List<Problem> findAll() {
        return jdbcSelectExecute.selectAll(Problem.class);
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }


    @Override
    public <U> Problem findOneIncludeRelation(U pk) {
        // Why InvoiceDetail is first because it has cid and pid
        return jdbcSelectExecute.selectDynamicRelation(
                InvoiceDetail.class,
                Problem.class,
                Company.class,
                "pid",
                "cid",
                "pid",
                new ProblemJoinInvoicesDetailResultSetExtractor(isAdmin()),
                pk
        );
    }

    @Override
    public <U> Problem findOneByPk(U pk) {
        return null;
    }

    @Override
    public Integer saveModel(Problem model) {
        return 0;
    }

    @Override
    public Integer editModelByPk(Problem model) {
        return 0;
    }

    @Override
    public <U> Integer removeModelByPk(U pk) {
        return 0;
    }

    // Keeps cost and description admin only, even if /api/problem/** is opened to more users later
    private static boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "admin".equals(authority.getAuthority()));
    }

    private static class ProblemJoinInvoicesDetailResultSetExtractor implements ResultSetExtractor<Problem> {

        private final boolean includeCostAndDescription;

        // Cost and description are admin only, same rule as /api/invoiceDetail/**
        private ProblemJoinInvoicesDetailResultSetExtractor(boolean includeCostAndDescription) {
            this.includeCostAndDescription = includeCostAndDescription;
        }

        @Override
        public Problem extractData(ResultSet rs) throws SQLException {
            Problem problem = new Problem();
            List<InvoiceDetail> invoicesDetail = new ArrayList<>();
            while (rs.next()) {

                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));

                InvoiceDetail invoiceDetail = new InvoiceDetail();
                invoiceDetail.setIvId(rs.getLong("iv_id"));
                invoiceDetail.setDateStart(rs.getDate("date_start"));
                invoiceDetail.setDateEnd(rs.getDate("date_end"));
                if (includeCostAndDescription) {
                    invoiceDetail.setCost(rs.getObject("cost", Float.class));
                    invoiceDetail.setDescription(rs.getString("description"));
                }

                Company company = new Company();
                company.setCid(rs.getLong("cid"));
                company.setName(rs.getString("name"));
                company.setAddress(rs.getString("address"));
                company.setcPhone(rs.getString("c_phone"));

                invoiceDetail.setCompany(company);

                invoicesDetail.add(invoiceDetail);

                problem.setInvoicesDetail(invoicesDetail);
            }

            return problem;
        }
    }
}
