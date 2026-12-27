package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Member;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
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
public class MemberDTO extends ModelJdbcExecuteHelper<Member> {

    private static final Logger log = LoggerFactory.getLogger(MemberDTO.class);

    @Override
    public List<Member> findAll() {
        return jdbcSelectExecute.selectAll(Member.class);
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    public List<Long> findAllOnlyMid() {
        return jdbcSelectExecute.selectAllOnlyColumn(Member.class, Long.class,"mid");
    }

    @Override
    public <U> Member findOneIncludeRelation(U pk) {
        return jdbcSelectExecute.selectDynamicRelation(
                InvoiceDetail.class,
                Member.class,
                Problem.class,
                "mid",
                "pid",
                "mid",
                new MemberJoinInvoicesDetailAndProblemResultSetExtractor(),
                pk
        );
    }

    @Override
    public <U> Member findOneByPk(U pk) {
        return jdbcSelectExecute.selectOne(Member.class,"mid",pk);
    }

    @Override
    public Integer saveModel(Member model) { // Basic
        try {
            return jdbcUpdateExecute.insertOne(Member.class,model);
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    @Override
    public Integer editModelByPk(Member model) { // Basic
        try {
            return jdbcUpdateExecute.updateOne(Member.class,model,"mid");
        } catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }
    }

    @Override
    public <U> Integer removeModelByPk(U pk) { // Check relation then remove
        int affectedRows = jdbcSelectExecute.selectCount(InvoiceDetail.class,"mid",pk);
        if(affectedRows > 0){
            List<Long> ivIds = jdbcSelectExecute.selectAllOnlyColumn(InvoiceDetail.class, Long.class,"iv_id","mid",pk);
            ivIds.forEach(ivId -> {
                // log.debug("Removing invoice by invoice detail id {} " , ivId);
                jdbcUpdateExecute.deleteOne(Invoice.class,"iv_id",ivId);
            });
            affectedRows = jdbcUpdateExecute.deleteOne(InvoiceDetail.class,"mid",pk);
            log.debug("invoice detail rows removed {} " , affectedRows);
        }
        affectedRows = jdbcUpdateExecute.deleteOne(Member.class,"mid",pk);
        return affectedRows;
    }

    private static class MemberJoinInvoicesDetailAndProblemResultSetExtractor implements ResultSetExtractor<Member> {
        @Override
        public Member extractData(ResultSet rs) throws SQLException {
            Member member = new Member();
            List<InvoiceDetail> invoicesDetail = new ArrayList<>();
            while (rs.next()) {

                member.setMid(rs.getLong("mid"));
                member.setBirthday(rs.getDate("birthday"));
                member.setFullname(rs.getString("fullname"));
                member.setGender(rs.getString("gender"));
                member.setmPhone(rs.getString("m_phone"));
                member.setRoomNumber(rs.getString("room_number"));

                InvoiceDetail invoiceDetail = new InvoiceDetail();
                invoiceDetail.setIvId(rs.getLong("iv_id"));
                invoiceDetail.setCost(rs.getFloat("cost"));
                invoiceDetail.setDateStart(rs.getDate("date_start"));
                invoiceDetail.setDescription(rs.getString("description"));
                invoiceDetail.setDateEnd(rs.getDate("date_end"));

                Problem problem = new Problem();
                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));

                invoiceDetail.setProblem(problem);
                invoicesDetail.add(invoiceDetail);

                member.setInvoicesDetail(invoicesDetail);
            }

            return member;
        }
    }
}
