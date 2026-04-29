package com.adderwave.airpivot.web.controller;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/flight-pricing")
public class AdminFlightPricingController {

    private final WebClient webClient = WebClient.create("http://localhost:14580");

    @GetMapping
    public String flightPricingPage(
            @RequestParam(value = "routeDeparture", required = false) String routeDeparture,
            @RequestParam(value = "routeArrival", required = false) String routeArrival,
            @RequestParam(value = "routeAirline", required = false) String routeAirline,
            @RequestParam(value = "policyMissingOnly", required = false) Boolean policyMissingOnly,
            @RequestParam(value = "policyAirline", required = false) String policyAirline,
            @RequestParam(value = "selectedAirline", required = false) String selectedAirline,
            @RequestParam(value = "routePage", defaultValue = "1") int routePage,
            @RequestParam(value = "routeSize", defaultValue = "10") int routeSize,
            @RequestParam(value = "policyPage", defaultValue = "1") int policyPage,
            @RequestParam(value = "policySize", defaultValue = "10") int policySize,
            Model model
    ) {
        List<FlightRouteFareReviewDto> routeFares = fetchRouteFares(routeDeparture, routeArrival, routeAirline, policyMissingOnly);
        List<FlightMarginPolicyReviewDto> policies = fetchPolicies(policyAirline);
        FlightMarginPolicyReviewDto selectedPolicy = fetchSelectedPolicy(selectedAirline);

        PageSlice<FlightRouteFareReviewDto> routeFarePage = paginate(routeFares, routePage, routeSize);
        PageSlice<FlightMarginPolicyReviewDto> policyPageResult = paginate(policies, policyPage, policySize);

        model.addAttribute("pageTitle", "항공가격 및 정책관리");

        model.addAttribute("routeFares", routeFarePage.getContent());
        model.addAttribute("policies", policyPageResult.getContent());
        model.addAttribute("selectedPolicy", selectedPolicy);

        model.addAttribute("routeFarePage", routeFarePage);
        model.addAttribute("policyPageResult", policyPageResult);

        model.addAttribute("routeDeparture", routeDeparture);
        model.addAttribute("routeArrival", routeArrival);
        model.addAttribute("routeAirline", routeAirline);
        model.addAttribute("policyMissingOnly", policyMissingOnly);
        model.addAttribute("policyAirline", policyAirline);
        model.addAttribute("selectedAirline", selectedAirline);

        model.addAttribute("routePage", routeFarePage.getCurrentPage());
        model.addAttribute("routeSize", routeFarePage.getPageSize());
        model.addAttribute("policyPage", policyPageResult.getCurrentPage());
        model.addAttribute("policySize", policyPageResult.getPageSize());

        return "admin/flight-pricing";
    }

    @PostMapping("/jobs/{jobName}")
    public String runPricingJob(
            @PathVariable("jobName") String jobName,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String result = webClient.post()
                    .uri("/flight-pricing-jobs/{jobName}", jobName)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            redirectAttributes.addFlashAttribute("message", result);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "배치 실행 실패: " + e.getMessage());
        }

        return "redirect:/admin/flight-pricing";
    }

    @PostMapping("/route-fares")
    public String updateRouteFare(
            @RequestParam("departure") String departure,
            @RequestParam("arrival") String arrival,
            @RequestParam("airline") String airline,
            @RequestParam("baseFare") int baseFare,

            @RequestParam(value = "routeDeparture", required = false) String routeDeparture,
            @RequestParam(value = "routeArrival", required = false) String routeArrival,
            @RequestParam(value = "routeAirline", required = false) String routeAirline,
            @RequestParam(value = "policyMissingOnly", required = false) Boolean policyMissingOnly,
            @RequestParam(value = "policyAirline", required = false) String policyAirline,
            @RequestParam(value = "selectedAirline", required = false) String selectedAirline,
            @RequestParam(value = "routePage", defaultValue = "1") int routePage,
            @RequestParam(value = "routeSize", defaultValue = "10") int routeSize,
            @RequestParam(value = "policyPage", defaultValue = "1") int policyPage,
            @RequestParam(value = "policySize", defaultValue = "10") int policySize,

            RedirectAttributes redirectAttributes
    ) {
        try {
            FlightRouteFareUpdateRequest request = new FlightRouteFareUpdateRequest();
            request.setBaseFare(baseFare);

            webClient.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/flight-route-fares")
                            .queryParam("departure", departure)
                            .queryParam("arrival", arrival)
                            .queryParam("airline", airline)
                            .build())
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(FlightRouteFareReviewDto.class)
                    .block();

            redirectAttributes.addFlashAttribute("message",
                    "원가 저장 완료: " + departure + " → " + arrival + " / " + airline);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "원가 저장 실패: " + e.getMessage());
        }

        addCommonQueryAttributes(
                redirectAttributes,
                routeDeparture, routeArrival, routeAirline, policyMissingOnly,
                policyAirline, selectedAirline,
                routePage, routeSize, policyPage, policySize
        );

        return "redirect:/admin/flight-pricing";
    }

    @PostMapping("/policies")
    public String updatePolicy(
            @ModelAttribute FlightMarginPolicyReviewDto form,

            @RequestParam(value = "routeDeparture", required = false) String routeDeparture,
            @RequestParam(value = "routeArrival", required = false) String routeArrival,
            @RequestParam(value = "routeAirline", required = false) String routeAirline,
            @RequestParam(value = "policyMissingOnly", required = false) Boolean policyMissingOnly,
            @RequestParam(value = "policyAirline", required = false) String policyAirline,
            @RequestParam(value = "routePage", defaultValue = "1") int routePage,
            @RequestParam(value = "routeSize", defaultValue = "10") int routeSize,
            @RequestParam(value = "policyPage", defaultValue = "1") int policyPage,
            @RequestParam(value = "policySize", defaultValue = "10") int policySize,

            RedirectAttributes redirectAttributes
    ) {
        try {
            webClient.put()
                    .uri("/flight-margin-policies/{airlineName}", form.getAirlineName())
                    .bodyValue(form)
                    .retrieve()
                    .bodyToMono(FlightMarginPolicyReviewDto.class)
                    .block();

            redirectAttributes.addFlashAttribute("message", "정책 저장 완료: " + form.getAirlineName());
            redirectAttributes.addAttribute("selectedAirline", form.getAirlineName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "정책 저장 실패: " + e.getMessage());
            redirectAttributes.addAttribute("selectedAirline", form.getAirlineName());
        }

        addCommonQueryAttributes(
                redirectAttributes,
                routeDeparture, routeArrival, routeAirline, policyMissingOnly,
                policyAirline, form.getAirlineName(),
                routePage, routeSize, policyPage, policySize
        );

        return "redirect:/admin/flight-pricing";
    }

    private List<FlightRouteFareReviewDto> fetchRouteFares(
            String routeDeparture,
            String routeArrival,
            String routeAirline,
            Boolean policyMissingOnly
    ) {
        try {
            FlightRouteFareReviewDto[] response = webClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/flight-route-fares");
                        if (hasText(routeDeparture)) {
                            builder = builder.queryParam("departure", routeDeparture);
                        }
                        if (hasText(routeArrival)) {
                            builder = builder.queryParam("arrival", routeArrival);
                        }
                        if (hasText(routeAirline)) {
                            builder = builder.queryParam("airline", routeAirline);
                        }
                        if (Boolean.TRUE.equals(policyMissingOnly)) {
                            builder = builder.queryParam("policyMissingOnly", true);
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .bodyToMono(FlightRouteFareReviewDto[].class)
                    .block();

            return response == null ? Collections.emptyList() : Arrays.asList(response);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<FlightMarginPolicyReviewDto> fetchPolicies(String policyAirline) {
        try {
            FlightMarginPolicyReviewDto[] response = webClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/flight-margin-policies");
                        if (hasText(policyAirline)) {
                            builder = builder.queryParam("airline", policyAirline);
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .bodyToMono(FlightMarginPolicyReviewDto[].class)
                    .block();

            return response == null ? Collections.emptyList() : Arrays.asList(response);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private FlightMarginPolicyReviewDto fetchSelectedPolicy(String selectedAirline) {
        if (!hasText(selectedAirline)) {
            return null;
        }

        try {
            return webClient.get()
                    .uri("/flight-margin-policies/{airlineName}", selectedAirline)
                    .retrieve()
                    .bodyToMono(FlightMarginPolicyReviewDto.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }

    private <T> PageSlice<T> paginate(List<T> fullList, int page, int size) {
        List<T> safeList = fullList == null ? Collections.emptyList() : fullList;

        int safeSize = size <= 0 ? 10 : size;
        int totalElements = safeList.size();
        int totalPages = totalElements == 0 ? 1 : (int) Math.ceil((double) totalElements / safeSize);
        int safePage = page <= 0 ? 1 : Math.min(page, totalPages);

        int fromIndex = Math.max(0, (safePage - 1) * safeSize);
        int toIndex = Math.min(totalElements, fromIndex + safeSize);

        List<T> content = fromIndex >= totalElements
                ? Collections.emptyList()
                : safeList.subList(fromIndex, toIndex);

        int blockSize = 5;
        int startPage = ((safePage - 1) / blockSize) * blockSize + 1;
        int endPage = Math.min(startPage + blockSize - 1, totalPages);

        return new PageSlice<>(
                content,
                safePage,
                safeSize,
                totalElements,
                totalPages,
                safePage > 1,
                safePage < totalPages,
                startPage,
                endPage
        );
    }

    private void addCommonQueryAttributes(
            RedirectAttributes redirectAttributes,
            String routeDeparture,
            String routeArrival,
            String routeAirline,
            Boolean policyMissingOnly,
            String policyAirline,
            String selectedAirline,
            int routePage,
            int routeSize,
            int policyPage,
            int policySize
    ) {
        if (hasText(routeDeparture)) {
            redirectAttributes.addAttribute("routeDeparture", routeDeparture);
        }
        if (hasText(routeArrival)) {
            redirectAttributes.addAttribute("routeArrival", routeArrival);
        }
        if (hasText(routeAirline)) {
            redirectAttributes.addAttribute("routeAirline", routeAirline);
        }
        if (policyMissingOnly != null) {
            redirectAttributes.addAttribute("policyMissingOnly", policyMissingOnly);
        }
        if (hasText(policyAirline)) {
            redirectAttributes.addAttribute("policyAirline", policyAirline);
        }
        if (hasText(selectedAirline)) {
            redirectAttributes.addAttribute("selectedAirline", selectedAirline);
        }

        redirectAttributes.addAttribute("routePage", routePage);
        redirectAttributes.addAttribute("routeSize", routeSize);
        redirectAttributes.addAttribute("policyPage", policyPage);
        redirectAttributes.addAttribute("policySize", policySize);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public static class PageSlice<T> {
        private final List<T> content;
        private final int currentPage;
        private final int pageSize;
        private final long totalElements;
        private final int totalPages;
        private final boolean hasPrevious;
        private final boolean hasNext;
        private final int startPage;
        private final int endPage;

        public PageSlice(
                List<T> content,
                int currentPage,
                int pageSize,
                long totalElements,
                int totalPages,
                boolean hasPrevious,
                boolean hasNext,
                int startPage,
                int endPage
        ) {
            this.content = content;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
            this.hasPrevious = hasPrevious;
            this.hasNext = hasNext;
            this.startPage = startPage;
            this.endPage = endPage;
        }

        public List<T> getContent() {
            return content;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public int getPageSize() {
            return pageSize;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public boolean isHasPrevious() {
            return hasPrevious;
        }

        public boolean isHasNext() {
            return hasNext;
        }

        public int getStartPage() {
            return startPage;
        }

        public int getEndPage() {
            return endPage;
        }
    }
}