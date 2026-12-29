package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.*;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceDTO extends ModelJdbcExecuteHelper<Invoice> {


    private final CompanyDTO companyDTO;

    public InvoiceDTO(CompanyDTO companyDTO) {
        this.companyDTO = companyDTO;
    }

    @Override
    public List<Invoice> findAll() {
        return jdbcSelectExecute.selectAll(Invoice.class);
    }

    /** Newest first */
    public List<Invoice> findAllIncludeRelation() {
        String sql = "select * from invoices_detail b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "join companies b3 \n" +
                "on b.cid = b3.cid \n" +
                "join users b4 \n" +
                "on b.uid = b4.id \n" +
                "join invoices b5\n" +
                "on b.iv_id = b5.iv_id \n" +
                "order by b5.date_create desc, b5.i_id desc";
        return jdbcSelectExecute.selectDynamicRelation(
                sql,
                new InvoicesJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor()
        );
    }

    /** What was billed from the first to the last day, both included. Each of the three may be null, and then counts everything */
    public IncomeReport findIncome(LocalDate from, LocalDate to, Long pid) {
        if (from != null && to != null && to.isBefore(from)) {
            throw notAllowed("The end date is before the start date");
        }
        List<Problem> types = pid == null ? List.of() : jdbcSelectExecute.selectAllWhere(Problem.class, "pid", pid);
        if (pid != null && types.isEmpty()) {
            throw notAllowed("This type of work does not exist");
        }
        List<Invoice> invoices = findAllIncludeRelation().stream().filter(invoice -> {
            LocalDate day = IncomeReport.dayOf(invoice);
            return (from == null || day != null && !day.isBefore(from))
                    && (to == null || day != null && !day.isAfter(to))
                    && (pid == null || pid.equals(invoice.getInvoiceDetail().getProblem().getPid()));
        }).toList();
        return new IncomeReport(from, to, pid == null ? null : types.get(0).getType(), invoices);
    }

    /** Invoices of one user, newest first */
    public List<Invoice> findAllIncludeRelationByUserId(Long userId) {
        String sql = "select * from invoices_detail b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "join companies b3 \n" +
                "on b.cid = b3.cid \n" +
                "join users b4 \n" +
                "on b.uid = b4.id \n" +
                "join invoices b5\n" +
                "on b.iv_id = b5.iv_id \n" +
                "where  b.uid = ? \n" +
                "order by b5.date_create desc, b5.i_id desc";
        return jdbcSelectExecute.selectDynamicRelation(
                sql,
                new InvoicesJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor(),
                userId
        );
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> Invoice findOneIncludeRelation(U pk) {
        String sql = "select * from invoices_detail b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "join companies b3 \n" +
                "on b.cid = b3.cid \n" +
                "join users b4 \n" +
                "on b.uid = b4.id \n" +
                "join invoices b5\n" +
                "on b.iv_id = b5.iv_id \n" +
                "where  b5.i_id = ?";
        return jdbcSelectExecute.selectDynamicRelation(
                sql,
                new InvoiceJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor(),
                pk
        );
    }

    /** Same as findOneIncludeRelation but by invoice detail id. invoiceDetail is null when there is no such row */
    public Invoice findOneIncludeRelationByIvId(Long ivId) {
        String sql = "select * from invoices_detail b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "join companies b3 \n" +
                "on b.cid = b3.cid \n" +
                "join users b4 \n" +
                "on b.uid = b4.id \n" +
                "join invoices b5\n" +
                "on b.iv_id = b5.iv_id \n" +
                "where  b.iv_id = ?";
        return jdbcSelectExecute.selectDynamicRelation(
                sql,
                new InvoiceJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor(),
                ivId
        );
    }

    @Override
    public <U> Invoice findOneByPk(U pk) {
        return null;
    }


    /** Bills a resident for work done by a company. The invoice and its detail are saved together, or not at all */
    @Override
    @Transactional
    public Integer saveModel(Invoice model) {
        InvoiceDetail detail = model.getInvoiceDetail();
        if (detail == null || detail.getUid() == null || detail.getCid() == null || detail.getPid() == null) {
            throw notAllowed("Choose a resident, a type of work and a company");
        }
        if (detail.getCost() == null || detail.getCost() <= 0) {
            throw notAllowed("The cost must be greater than 0");
        }
        if (detail.getDateStart() == null || detail.getDateEnd() == null || detail.getDateEnd().before(detail.getDateStart())) {
            throw notAllowed("Choose a start date and an end date that is not before it");
        }
        if (!companyDTO.doesWork(detail.getCid(), detail.getPid())) {
            throw notAllowed("This company does not do this type of work");
        }
        try {
            jdbcUpdateExecute.insertOne(InvoiceDetail.class, detail);
            model.setIvId(jdbcSelectExecute.selectLastInsertId());
            return jdbcUpdateExecute.insertOne(Invoice.class, model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    private static ContentNotAllowed notAllowed(String message) {
        return new ContentNotAllowed(new RuntimeException(message));
    }

    @Override
    public Integer editModelByPk(Invoice model) {
        return 0;
    }

    @Override
    public <U> Integer removeModelByPk(U pk) {
        // delect invoice then invoice detail
        // int rowsAffected = jdbcUpdateExecute.deleteOne(Invoice.class,"i_id",pk);
        int rowsAffected = jdbcSelectExecute.selectCount(Invoice.class, "i_id", pk);
        if (rowsAffected > 0) {
            List<Long> iv_id = jdbcSelectExecute.selectAllOnlyColumn(Invoice.class, Long.class, "iv_id", "i_id", pk);
            // log.debug("invoice detail that you ganna delete is {}",iv_id.get(0));
            rowsAffected = jdbcUpdateExecute.deleteOne(InvoiceDetail.class, "iv_id", iv_id.get(0));
        }
        rowsAffected = jdbcUpdateExecute.deleteOne(Invoice.class, "i_id", pk);
        return rowsAffected;
    }

    private static class InvoiceJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor implements ResultSetExtractor<Invoice> {
        @Override
        public Invoice extractData(ResultSet rs) throws SQLException {
            Invoice invoice = new Invoice();
            while (rs.next()) {

                invoice.setiId(rs.getLong("i_id"));
                invoice.setDateCreate(rs.getDate("date_create"));

                InvoiceDetail invoiceDetail = new InvoiceDetail();
                invoiceDetail.setIvId(rs.getLong("iv_id"));
                invoiceDetail.setCost(rs.getFloat("cost"));
                invoiceDetail.setDateStart(rs.getDate("date_start"));
                invoiceDetail.setDescription(rs.getString("description"));
                invoiceDetail.setDateEnd(rs.getDate("date_end"));

                User user = new User();
                user.setId(rs.getLong("uid"));
                user.setFullname(rs.getString("fullname"));
                user.setPhone(rs.getString("phone"));
                user.setRoomNumber(rs.getString("room_number"));

                Problem problem = new Problem();
                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));

                Company company = new Company();
                company.setCid(rs.getLong("cid"));
                company.setName(rs.getString("name"));
                company.setAddress(rs.getString("address"));
                company.setcPhone(rs.getString("c_phone"));


                invoiceDetail.setProblem(problem);
                invoiceDetail.setCompany(company);
                invoiceDetail.setUser(user);

                invoice.setInvoiceDetail(invoiceDetail);

            }

            return invoice;
        }
    }

    private static class InvoicesJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor implements ResultSetExtractor<List<Invoice>> {
        @Override
        public List<Invoice >  extractData(ResultSet rs) throws SQLException {
           List<Invoice > invoices = new ArrayList<>();
            while (rs.next()) {
                Invoice invoice = new Invoice();
                invoice.setiId(rs.getLong("i_id"));
                invoice.setDateCreate(rs.getDate("date_create"));

                InvoiceDetail invoiceDetail = new InvoiceDetail();
                invoiceDetail.setIvId(rs.getLong("iv_id"));
                invoiceDetail.setCost(rs.getFloat("cost"));
                invoiceDetail.setDateStart(rs.getDate("date_start"));
                invoiceDetail.setDescription(rs.getString("description"));
                invoiceDetail.setDateEnd(rs.getDate("date_end"));

                User user = new User();
                user.setId(rs.getLong("uid"));
                user.setFullname(rs.getString("fullname"));
                user.setPhone(rs.getString("phone"));
                user.setRoomNumber(rs.getString("room_number"));

                Problem problem = new Problem();
                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));

                Company company = new Company();
                company.setCid(rs.getLong("cid"));
                company.setName(rs.getString("name"));
                company.setAddress(rs.getString("address"));
                company.setcPhone(rs.getString("c_phone"));


                invoiceDetail.setProblem(problem);
                invoiceDetail.setCompany(company);
                invoiceDetail.setUser(user);

                invoice.setInvoiceDetail(invoiceDetail);

                invoices.add(invoice);

            }

            return invoices;
        }
    }
}
