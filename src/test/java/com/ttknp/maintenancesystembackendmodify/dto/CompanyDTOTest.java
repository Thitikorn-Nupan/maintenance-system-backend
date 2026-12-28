package com.ttknp.maintenancesystembackendmodify.dto;

import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.exception.ContentNotAllowed;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanyDTOTest {

    private final CompanyDTO companyDTO = new CompanyDTO();

    @Test
    void refusesHalfAnAddress() {
        Company company = company("10160");
        company.setProvince(" ");
        assertThrows(ContentNotAllowed.class, () -> companyDTO.saveModel(company));
        assertThrows(ContentNotAllowed.class, () -> companyDTO.editModelByPk(company));
    }

    @Test
    void refusesAPostcodeThatIsNotFiveDigits() {
        assertThrows(ContentNotAllowed.class, () -> companyDTO.saveModel(company("1016")));
    }

    private static Company company(String postcode) {
        Company company = new Company();
        company.setStreet("1/2");
        company.setSubdistrict("บางแค");
        company.setDistrict("บางแค");
        company.setProvince("กรุงเทพมหานคร");
        company.setPostcode(postcode);
        return company;
    }

}
