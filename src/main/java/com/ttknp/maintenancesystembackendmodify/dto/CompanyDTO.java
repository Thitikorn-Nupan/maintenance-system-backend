package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.CompanyProblem;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

@Service
public class CompanyDTO extends ModelJdbcExecuteHelper<Company> {

    /** Every company with the types of work it does, newest first */
    @Override
    public List<Company> findAll() {
        List<Company> companies = jdbcSelectExecute.selectAll(Company.class);
        companies.sort(Comparator.comparing(Company::getCid).reversed());
        Map<Long, List<Problem>> problems = findProblemsByCid();
        companies.forEach(company -> company.setProblems(problems.getOrDefault(company.getCid(), List.of())));
        return companies;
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
        Company company = jdbcSelectExecute.selectOne(Company.class,"cid",pk);
        company.setProblems(findProblemsByCid().getOrDefault(company.getCid(), List.of()));
        return company;
    }

    public boolean doesWork(Long cid, Long pid) {
        return jdbcSelectExecute.selectAllOnlyColumn(CompanyProblem.class, Long.class, "pid", "cid", cid).contains(pid);
    }

    @Override
    @Transactional
    public Integer saveModel(Company model) {
        checkAddress(model);
        try {
            int rowsAffected = jdbcUpdateExecute.insertOne(Company.class,model);
            saveProblems(jdbcSelectExecute.selectLastInsertId(), model.getProblems());
            return rowsAffected;
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Without problems in the request, the current ones stay */
    @Override
    @Transactional
    public Integer editModelByPk(Company model) {
        checkAddress(model);
        try {
            int rowsAffected = jdbcUpdateExecute.updateOne(Company.class,model,"cid");
            if (rowsAffected > 0 && model.getProblems() != null) {
                jdbcUpdateExecute.deleteOne(CompanyProblem.class, "cid", model.getCid());
                saveProblems(model.getCid(), model.getProblems());
            }
            return rowsAffected;
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    /** Removes the invoices of the company too. Its types of work go along by the foreign key */
    @Override
    @Transactional
    public <U> Integer removeModelByPk(U pk) {
        jdbcSelectExecute.selectAllOnlyColumn(InvoiceDetail.class, Long.class, "iv_id", "cid", pk)
                .forEach(ivId -> jdbcUpdateExecute.deleteOne(Invoice.class, "iv_id", ivId));
        jdbcUpdateExecute.deleteOne(InvoiceDetail.class, "cid", pk);
        return jdbcUpdateExecute.deleteOne(Company.class,"cid",pk);
    }

    /** The parts of the address come together or not at all */
    private static void checkAddress(Company company) {
        List<String> parts = Stream.of(company.getStreet(), company.getSubdistrict(), company.getDistrict(), company.getProvince(), company.getPostcode())
                .filter(part -> part != null && !part.isBlank())
                .toList();
        if (parts.isEmpty()) {
            return;
        }
        if (parts.size() < 5 || !company.getPostcode().matches("\\d{5}")) {
            throw new ContentNotAllowed(new RuntimeException("The address is not complete"));
        }
    }

    private void saveProblems(Long cid, List<Problem> problems) throws IllegalAccessException {
        if (problems == null) {
            return;
        }
        for (Long pid : problems.stream().map(Problem::getPid).filter(Objects::nonNull).distinct().toList()) {
            jdbcUpdateExecute.insertOne(CompanyProblem.class, new CompanyProblem(cid, pid));
        }
    }

    private Map<Long, List<Problem>> findProblemsByCid() {
        String sql = "select b.cid, b2.pid, b2.type from companies_problems b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "order by b2.type";
        return jdbcSelectExecute.selectDynamicRelation(sql, (ResultSetExtractor<Map<Long, List<Problem>>>) rs -> {
            Map<Long, List<Problem>> problems = new HashMap<>();
            while (rs.next()) {
                Problem problem = new Problem();
                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));
                problems.computeIfAbsent(rs.getLong("cid"), cid -> new ArrayList<>()).add(problem);
            }
            return problems;
        });
    }

}
