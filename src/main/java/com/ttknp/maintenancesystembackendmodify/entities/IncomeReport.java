package com.ttknp.maintenancesystembackendmodify.entities;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * What was billed in a period. An invoice counts on the day it was made, because the system does not know when it is paid.
 *
 * @param from     the first day, or null for everything until `to`
 * @param to       the last day, or null for everything since `from`
 * @param type     the only type of work it is about, or null for all of them
 * @param invoices oldest first
 */
public record IncomeReport(LocalDate from, LocalDate to, String type, List<Invoice> invoices) {

    /** What the invoices of one month, type of work or company add up to */
    public record Line<K>(K name, int count, long amount) {
    }

    public IncomeReport {
        invoices = invoices.stream()
                .sorted(Comparator.comparing(IncomeReport::dayOf, Comparator.nullsFirst(Comparator.naturalOrder())).thenComparing(Invoice::getiId))
                .toList();
    }

    /** The day the invoice was made. An old invoice may have none */
    public static LocalDate dayOf(Invoice invoice) {
        return invoice.getDateCreate() == null ? null : new java.sql.Date(invoice.getDateCreate().getTime()).toLocalDate();
    }

    /** Whole baht, because the column has no decimals */
    public static long amountOf(Invoice invoice) {
        Float cost = invoice.getInvoiceDetail().getCost();
        return cost == null ? 0 : cost.longValue();
    }

    public long total() {
        return sum(invoices);
    }

    public long average() {
        return invoices.isEmpty() ? 0 : Math.round((double) total() / invoices.size());
    }

    /** Oldest first. Invoices without a date are not in here */
    public List<Line<YearMonth>> byMonth() {
        Map<YearMonth, List<Invoice>> months = invoices.stream().filter(invoice -> dayOf(invoice) != null)
                .collect(Collectors.groupingBy(invoice -> YearMonth.from(dayOf(invoice)), TreeMap::new, Collectors.toList()));
        return lines(months);
    }

    /** The largest amount first */
    public List<Line<String>> byType() {
        return largestFirst(invoice -> invoice.getInvoiceDetail().getProblem().getType());
    }

    /** The largest amount first */
    public List<Line<String>> byCompany() {
        return largestFirst(invoice -> invoice.getInvoiceDetail().getCompany().getName());
    }

    private List<Line<String>> largestFirst(Function<Invoice, String> name) {
        Map<String, List<Invoice>> groups = invoices.stream()
                .collect(Collectors.groupingBy(invoice -> name.apply(invoice) == null ? "-" : name.apply(invoice), TreeMap::new, Collectors.toList()));
        return lines(groups).stream().sorted(Comparator.comparing(Line<String>::amount).reversed()).toList();
    }

    private static <K> List<Line<K>> lines(Map<K, List<Invoice>> groups) {
        return groups.entrySet().stream().map(group -> new Line<>(group.getKey(), group.getValue().size(), sum(group.getValue()))).toList();
    }

    private static long sum(List<Invoice> invoices) {
        return invoices.stream().mapToLong(IncomeReport::amountOf).sum();
    }

}
