package com.ttknp.maintenancesystembackendmodify.services.excel;

import com.ttknp.maintenancesystembackendmodify.entities.IncomeReport;
import com.ttknp.maintenancesystembackendmodify.entities.Invoice;
import com.ttknp.maintenancesystembackendmodify.entities.InvoiceDetail;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The income of a period as an Excel file to go on working with. Every sheet is a plain table: names in the first row,
 * then one row each, with real dates and numbers. So it can be sorted, filtered and put in a pivot table right away.
 */
@Service
public class IncomeReportExcelService {

    private record Column(String name, int width) {
    }

    private static final List<Column> INVOICES = List.of(
            new Column("Invoice", 10), new Column("Invoice date", 13), new Column("Resident", 28), new Column("Room", 9),
            new Column("Resident phone", 16), new Column("Type of work", 18), new Column("Company", 32), new Column("Company phone", 16),
            new Column("Start date", 13), new Column("End date", 13), new Column("Work and materials", 50), new Column("Cost", 14));

    public byte[] create(IncomeReport report) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Workbook workbook = new Workbook(out, "Maintenance System", "1.0")) {
            Worksheet invoices = sheet(workbook, "Invoices", INVOICES, report.invoices().size());
            int row = 1;
            for (Invoice invoice : report.invoices()) {
                InvoiceDetail detail = invoice.getInvoiceDetail();
                invoices.value(row, 0, invoice.getiId());
                date(invoices, row, 1, IncomeReport.dayOf(invoice));
                invoices.value(row, 2, detail.getUser().getFullname());
                invoices.value(row, 3, detail.getUser().getRoomNumber());
                invoices.value(row, 4, detail.getUser().getPhone());
                invoices.value(row, 5, detail.getProblem().getType());
                invoices.value(row, 6, detail.getCompany().getName());
                invoices.value(row, 7, detail.getCompany().getcPhone());
                date(invoices, row, 8, day(detail.getDateStart()));
                date(invoices, row, 9, day(detail.getDateEnd()));
                invoices.value(row, 10, oneLine(detail.getDescription()));
                money(invoices, row, 11, IncomeReport.amountOf(invoice));
                row++;
            }

            Worksheet months = sheet(workbook, "By month", List.of(new Column("Year", 10), new Column("Month", 10), new Column("Invoices", 12), new Column("Income", 16)), report.byMonth().size());
            row = 1;
            for (var line : report.byMonth()) {
                months.value(row, 0, line.name().getYear());
                months.value(row, 1, line.name().getMonthValue());
                months.value(row, 2, line.count());
                money(months, row++, 3, line.amount());
            }
            groups(workbook, "By type of work", "Type of work", report.byType());
            groups(workbook, "By company", "Company", report.byCompany());
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return out.toByteArray();
    }

    private static void groups(Workbook workbook, String sheetName, String columnName, List<IncomeReport.Line<String>> lines) {
        Worksheet sheet = sheet(workbook, sheetName, List.of(new Column(columnName, 32), new Column("Invoices", 12), new Column("Income", 16)), lines.size());
        int row = 1;
        for (IncomeReport.Line<String> line : lines) {
            sheet.value(row, 0, line.name());
            sheet.value(row, 1, line.count());
            money(sheet, row++, 2, line.amount());
        }
    }

    private static Worksheet sheet(Workbook workbook, String name, List<Column> columns, int rows) {
        Worksheet sheet = workbook.newWorksheet(name);
        for (int i = 0; i < columns.size(); i++) {
            sheet.value(0, i, columns.get(i).name());
            sheet.width(i, columns.get(i).width());
        }
        sheet.range(0, 0, 0, columns.size() - 1).style().bold().fillColor("E5EDDF").set();
        sheet.freezePane(0, 1);
        sheet.setAutoFilter(0, 0, rows, columns.size() - 1);
        return sheet;
    }

    private static void date(Worksheet sheet, int row, int column, LocalDate date) {
        if (date != null) {
            sheet.value(row, column, date);
            sheet.style(row, column).format("dd/mm/yyyy").set();
        }
    }

    private static void money(Worksheet sheet, int row, int column, long amount) {
        sheet.value(row, column, amount);
        sheet.style(row, column).format("#,##0").set();
    }

    private static LocalDate day(java.util.Date date) {
        return date == null ? null : new java.sql.Date(date.getTime()).toLocalDate();
    }

    /** Rows of the same height are easier to read and to copy */
    private static String oneLine(String description) {
        return description == null ? null
                : description.lines().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.joining(", "));
    }

}
