package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.*;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Service;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceDTO extends ModelJdbcExecuteHelper<Invoice> {


    private static final Logger log = LoggerFactory.getLogger(InvoiceDTO.class);

    @Override
    public List<Invoice> findAll() {
        return jdbcSelectExecute.selectAll(Invoice.class);
    }

    public List<Invoice> findAllIncludeRelation() {
        String sql = "select * from invoices_detail b \n" +
                "join problems b2 \n" +
                "on b.pid = b2.pid \n" +
                "join companies b3 \n" +
                "on b.cid = b3.cid \n" +
                "join members b4 \n" +
                "on b.mid = b4.mid \n" +
                "join invoices b5\n" +
                "on b.iv_id = b5.iv_id \n";
        return jdbcSelectExecute.selectDynamicRelation(
                sql,
                new InvoicesJoinInvoicesDetailAndProblemAndMemberAndCompanyResultSetExtractor()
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
                "join members b4 \n" +
                "on b.mid = b4.mid \n" +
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
                "join members b4 \n" +
                "on b.mid = b4.mid \n" +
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


    @Override
    public Integer saveModel(Invoice model) {
        try {

            int rowsAffected = jdbcUpdateExecute.insertOne(InvoiceDetail.class, model.getInvoiceDetail());
            if (rowsAffected > 0) {
                Integer lastIv_id = jdbcSelectExecute.selectMax(InvoiceDetail.class, "iv_id");
                log.debug("last Iv_id = {} ", lastIv_id);
                model.setIvId(Long.valueOf(lastIv_id));
                rowsAffected = jdbcUpdateExecute.insertOne(Invoice.class, model);
                log.debug("rowsAffected (created invoice) = {} ", rowsAffected);
            }
            return rowsAffected;
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }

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

                Member member = new Member();
                member.setMid(rs.getLong("mid"));
                member.setBirthday(rs.getDate("birthday"));
                member.setFullname(rs.getString("fullname"));
                member.setGender(rs.getString("gender"));
                member.setmPhone(rs.getString("m_phone"));
                member.setRoomNumber(rs.getString("room_number"));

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
                invoiceDetail.setMember(member);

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

                Member member = new Member();
                member.setMid(rs.getLong("mid"));
                member.setBirthday(rs.getDate("birthday"));
                member.setFullname(rs.getString("fullname"));
                member.setGender(rs.getString("gender"));
                member.setmPhone(rs.getString("m_phone"));
                member.setRoomNumber(rs.getString("room_number"));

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
                invoiceDetail.setMember(member);

                invoice.setInvoiceDetail(invoiceDetail);

                invoices.add(invoice);

            }

            return invoices;
        }
    }
}
