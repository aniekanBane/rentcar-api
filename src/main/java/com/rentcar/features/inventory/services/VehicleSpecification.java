package com.rentcar.features.inventory.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.inventory.Vehicle_;
import com.rentcar.domain.shared.BaseEntity_;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.utils.CollectionUtil;
import com.rentcar.utils.StringUtil;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleSpecification {

    public static Specification<Vehicle> matches(VehicleListFilter filter) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();

            addAgenciesPredicate(predicates, root, filter.agencies());
            addStatusesPredicate(predicates, root, filter.statuses());
            addCategoriesPredicate(predicates, root, filter.categories());
            addMakesPredicate(predicates, root, filter.makes());
            addModelsPredicate(predicates, root, filter.models());
            addColorsPredicate(predicates, root, filter.colors());
            addDailyRateRangePredicate(predicates, root, builder, filter.minDailyRate(), filter.maxDailyRate());
            addYearRangePredicate(predicates, root, builder, filter.minYear(), filter.maxYear());
            addKilometersDrivenPredicate(predicates, root, builder, filter.maxKilometersDriven());
            addSearchPredicate(predicates, root, builder, filter.search());

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static void addSearchPredicate(
            List<Predicate> predicates, Root<Vehicle> root, CriteriaBuilder builder, @Nullable String search) {
        if (StringUtil.isNullOrBlank(search)) return;

        String pattern = "%" + StringUtil.escapeLikePattern(search.trim()) + "%";
        predicates.add(builder.or(
                builder.like(root.get(Vehicle_.make), pattern, '\\'),
                builder.like(root.get(Vehicle_.model), pattern, '\\')));
    }

    private static void addDailyRateRangePredicate(
            List<Predicate> predicates,
            Root<Vehicle> root,
            CriteriaBuilder builder,
            @Nullable Integer minDailyRate,
            @Nullable Integer maxDailyRate) {
        if (minDailyRate != null) {
            predicates.add(builder.greaterThanOrEqualTo(
                    root.get(Vehicle_.dailyBaseRate), MonetaryAmount.valueOf(minDailyRate)));
        }

        if (maxDailyRate != null) {
            predicates.add(
                    builder.lessThanOrEqualTo(root.get(Vehicle_.dailyBaseRate), MonetaryAmount.valueOf(maxDailyRate)));
        }
    }

    private static void addYearRangePredicate(
            List<Predicate> predicates,
            Root<Vehicle> root,
            CriteriaBuilder builder,
            @Nullable Integer minYear,
            @Nullable Integer maxYear) {
        if (minYear != null) {
            predicates.add(builder.greaterThanOrEqualTo(root.get(Vehicle_.year), minYear));
        }

        if (maxYear != null) {
            predicates.add(builder.lessThanOrEqualTo(root.get(Vehicle_.year), maxYear));
        }
    }

    private static void addKilometersDrivenPredicate(
            List<Predicate> predicates,
            Root<Vehicle> root,
            CriteriaBuilder builder,
            @Nullable Integer maxKilometersDriven) {
        if (maxKilometersDriven != null) {
            predicates.add(
                    builder.lessThanOrEqualTo(root.get(Vehicle_.kilometersDriven), maxKilometersDriven.doubleValue()));
        }
    }

    private static void addCategoriesPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<VehicleCategory> categories) {
        if (CollectionUtil.isNullOrEmpty(categories)) return;

        predicates.add(root.get(Vehicle_.category).in(categories));
    }

    private static void addStatusesPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<VehicleStatus> statuses) {
        if (CollectionUtil.isNullOrEmpty(statuses)) return;

        predicates.add(root.get(Vehicle_.status).in(statuses));
    }

    private static void addMakesPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<String> makes) {
        if (CollectionUtil.isNullOrEmpty(makes)) return;

        predicates.add(root.get(Vehicle_.make).in(makes));
    }

    private static void addModelsPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<String> models) {
        if (CollectionUtil.isNullOrEmpty(models)) return;

        predicates.add(root.get(Vehicle_.model).in(models));
    }

    private static void addColorsPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<String> colors) {
        if (CollectionUtil.isNullOrEmpty(colors)) return;

        predicates.add(root.get(Vehicle_.color).in(colors));
    }

    private static void addAgenciesPredicate(
            List<Predicate> predicates, Root<Vehicle> root, @Nullable List<UUID> agencies) {
        if (CollectionUtil.isNullOrEmpty(agencies)) return;

        predicates.add(root.get(Vehicle_.agency).get(BaseEntity_.id).in(agencies));
    }
}
