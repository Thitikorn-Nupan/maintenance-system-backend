package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import com.ttknp.maintenancesystembackendmodify.entities.Member;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import com.ttknp.maintenancesystembackendmodify.helpers.jdbc.ModelJdbcExecuteHelper;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
@Service
public class InvoiceDetailDTO extends ModelJdbcExecuteHelper<InvoiceDetail> {


    @Override
    public List<InvoiceDetail> findAll() {
        return List.of();
    }

    @Override
    public <U> List<U> findAllOnlyColumn(String columnName) {
        return List.of();
    }

    @Override
    public <U> InvoiceDetail findOneIncludeRelation(U pk) {
        return  jdbcSelectExecute.selectDynamicRelation(
                InvoiceDetail.class,
                Problem.class,
                Company.class,
                Member.class,
                "pid",
                "cid",
                "mid",
                "iv_id",
                new InvoiceDtailJoinProblemAndCompanyAndMemberResultSetExtractor(),
                pk
        );
    }

    @Override
    public <U> InvoiceDetail findOneByPk(U pk) {
        return null;
    }

    @Override
    public Integer saveModel(InvoiceDetail model) {
        return 0;
    }

    @Override
    public Integer editModelByPk(InvoiceDetail model) {
        try {
            return jdbcUpdateExecute.updateOne(InvoiceDetail.class,model,"iv_id");
        }  catch (Exception exception) {
            throw new ContentNotAllowed(exception);
        }

    }

    @Override
    public <U> Integer removeModelByPk(U pk) {
        return 0;
    }

    private static class InvoiceDtailJoinProblemAndCompanyAndMemberResultSetExtractor implements ResultSetExtractor<InvoiceDetail> {
        @Override
        public InvoiceDetail extractData(ResultSet rs) throws SQLException {
            InvoiceDetail invoiceDetail = new InvoiceDetail();
            while (rs.next()) {

                invoiceDetail.setIvId(rs.getLong("iv_id"));
                invoiceDetail.setCost(rs.getFloat("cost"));
                invoiceDetail.setDateStart(rs.getDate("date_start"));
                invoiceDetail.setDescription(rs.getString("description"));
                invoiceDetail.setDateEnd(rs.getDate("date_end"));

                Company company = new Company();
                company.setCid(rs.getLong("cid"));
                company.setName(rs.getString("name"));
                company.setAddress(rs.getString("address"));
                company.setcPhone(rs.getString("c_phone"));

                Problem problem = new Problem();
                problem.setPid(rs.getLong("pid"));
                problem.setType(rs.getString("type"));

                Member member = new Member();
                member.setMid(rs.getLong("mid"));
                member.setBirthday(rs.getDate("birthday"));
                member.setFullname(rs.getString("fullname"));
                member.setGender(rs.getString("gender"));
                member.setmPhone(rs.getString("m_phone"));
                member.setRoomNumber(rs.getString("room_number"));

                invoiceDetail.setCompany(company);
                invoiceDetail.setProblem(problem);
                invoiceDetail.setMember(member);
            }

            return invoiceDetail;
        }
    }
}
