package com.sharecircle.service;

import com.sharecircle.dao.InsightsDAO;
import com.sharecircle.model.CommunityStats;
import com.sharecircle.model.DemandInsight;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java Community Demand Intelligence engine using Collections, grouping,
 * sorting, and SQL aggregations (zero external AI/ML services).
 */
public class DemandIntelligenceService {

    private final InsightsDAO insightsDAO = new InsightsDAO();

    public static class IntelligenceReport {
        private final CommunityStats communityStats;
        private final List<DemandInsight> mostRequestedResources;
        private final List<DemandInsight> mostAvailableResources;
        private final List<DemandInsight> highestDemandCategories;
        private final List<DemandInsight> insufficientAvailabilityResources;

        public IntelligenceReport(CommunityStats communityStats,
                                  List<DemandInsight> mostRequestedResources,
                                  List<DemandInsight> mostAvailableResources,
                                  List<DemandInsight> highestDemandCategories,
                                  List<DemandInsight> insufficientAvailabilityResources) {
            this.communityStats = communityStats;
            this.mostRequestedResources = mostRequestedResources;
            this.mostAvailableResources = mostAvailableResources;
            this.highestDemandCategories = highestDemandCategories;
            this.insufficientAvailabilityResources = insufficientAvailabilityResources;
        }

        public CommunityStats getCommunityStats() { return communityStats; }
        public List<DemandInsight> getMostRequestedResources() { return mostRequestedResources; }
        public List<DemandInsight> getMostAvailableResources() { return mostAvailableResources; }
        public List<DemandInsight> getHighestDemandCategories() { return highestDemandCategories; }
        public List<DemandInsight> getInsufficientAvailabilityResources() { return insufficientAvailabilityResources; }
    }

    public CommunityStats getCommunityStats() {
        CommunityStats stats = insightsDAO.fetchCommunityStats();
        int totalReq = stats.getTotalRequests();
        int rate = totalReq > 0 ? Math.min(100, Math.round((stats.getCompletedExchanges() * 100.0f) / totalReq)) : 0;
        stats.setFulfillmentRatePercent(rate);
        return stats;
    }

    public IntelligenceReport analyzeDemand() {
        CommunityStats stats = getCommunityStats();
        List<DemandInsight> rawRows = insightsDAO.fetchResourceDemandRows();

        // 1. Most Requested Resources (sorted via Java Comparator)
        List<DemandInsight> mostRequested = new ArrayList<>();
        for (DemandInsight row : rawRows) {
            if (row.getRequestCount() > 0) {
                mostRequested.add(copyInsight(row));
            }
        }
        mostRequested.sort(Comparator
                .comparingInt(DemandInsight::getRequestCount).reversed()
                .thenComparingInt(DemandInsight::getPendingCount).reversed()
                .thenComparing(DemandInsight::getLabel));
        if (mostRequested.size() > 6) {
            mostRequested = new ArrayList<>(mostRequested.subList(0, 6));
        }
        normalizeBars(mostRequested, DemandInsight::getRequestCount);

        // 2. Group by Category using Java Map for Highest-Demand Categories & Most Available Supply
        Map<String, DemandInsight> byCategory = new LinkedHashMap<>();
        for (DemandInsight row : rawRows) {
            DemandInsight cat = byCategory.computeIfAbsent(row.getCategoryName(), k -> {
                DemandInsight d = new DemandInsight();
                d.setLabel(k);
                d.setCategoryName(k);
                return d;
            });
            cat.setRequestCount(cat.getRequestCount() + row.getRequestCount());
            cat.setPendingCount(cat.getPendingCount() + row.getPendingCount());
            cat.setCompletedCount(cat.getCompletedCount() + row.getCompletedCount());
            cat.setAvailableCount(cat.getAvailableCount() + row.getAvailableCount());
            cat.setTotalSupplyCount(cat.getTotalSupplyCount() + row.getTotalSupplyCount());
        }

        List<DemandInsight> categoryDemand = new ArrayList<>(byCategory.values());
        for (DemandInsight cat : categoryDemand) {
            int gap = Math.max(0, cat.getPendingCount() - cat.getAvailableCount());
            cat.setShortageGap(gap);
        }
        categoryDemand.sort(Comparator
                .comparingInt(DemandInsight::getRequestCount).reversed()
                .thenComparingInt(DemandInsight::getPendingCount).reversed()
                .thenComparing(DemandInsight::getLabel));
        normalizeBars(categoryDemand, DemandInsight::getRequestCount);

        // 3. Most Frequently Available Categories / Supply Abundance
        List<DemandInsight> mostAvailable = new ArrayList<>(byCategory.values());
        mostAvailable.sort(Comparator
                .comparingInt(DemandInsight::getAvailableCount).reversed()
                .thenComparingInt(DemandInsight::getTotalSupplyCount).reversed()
                .thenComparing(DemandInsight::getLabel));
        normalizeBars(mostAvailable, DemandInsight::getAvailableCount);

        // 4. Resources with Insufficient Availability (demand exceeds available supply)
        List<DemandInsight> insufficient = new ArrayList<>();
        for (DemandInsight row : rawRows) {
            int gap = row.getPendingCount() - row.getAvailableCount();
            boolean highDemandZeroAvailable = row.getAvailableCount() == 0 && row.getRequestCount() >= 2;
            if (gap > 0 || highDemandZeroAvailable) {
                DemandInsight item = copyInsight(row);
                int effectiveGap = Math.max(gap, row.getRequestCount() - row.getCompletedCount());
                item.setShortageGap(Math.max(1, effectiveGap));
                item.setInsightNote(row.getAvailableCount() == 0
                        ? "Currently reserved/unavailable with " + row.getRequestCount() + " community requests"
                        : row.getPendingCount() + " waiting requests vs. 1 available listing");
                insufficient.add(item);
            }
        }
        insufficient.sort(Comparator
                .comparingInt(DemandInsight::getShortageGap).reversed()
                .thenComparingInt(DemandInsight::getPendingCount).reversed());
        normalizeBars(insufficient, DemandInsight::getShortageGap);

        return new IntelligenceReport(stats, mostRequested, mostAvailable, categoryDemand, insufficient);
    }

    private interface MetricExtractor {
        int extract(DemandInsight d);
    }

    private void normalizeBars(List<DemandInsight> items, MetricExtractor extractor) {
        int max = 0;
        for (DemandInsight d : items) {
            max = Math.max(max, extractor.extract(d));
        }
        for (DemandInsight d : items) {
            int val = extractor.extract(d);
            int pct = max > 0 ? Math.max(8, Math.round((val * 100.0f) / max)) : 0;
            d.setBarPercentage(val == 0 ? 0 : pct);
        }
    }

    private DemandInsight copyInsight(DemandInsight src) {
        DemandInsight d = new DemandInsight();
        d.setId(src.getId());
        d.setLabel(src.getLabel());
        d.setCategoryName(src.getCategoryName());
        d.setResourceType(src.getResourceType());
        d.setRequestCount(src.getRequestCount());
        d.setPendingCount(src.getPendingCount());
        d.setAvailableCount(src.getAvailableCount());
        d.setTotalSupplyCount(src.getTotalSupplyCount());
        d.setCompletedCount(src.getCompletedCount());
        d.setShortageGap(src.getShortageGap());
        return d;
    }
}
