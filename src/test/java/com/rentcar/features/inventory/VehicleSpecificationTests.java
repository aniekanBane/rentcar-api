package com.rentcar.features.inventory;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

import com.rentcar.TestcontainersConfiguration;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.features.inventory.services.VehicleSpecification;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.objectfactories.OrganizationTestFactory;
import com.rentcar.persistence.config.JpaAuditingConfig;
import com.rentcar.persistence.repositories.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;

/** JPA slice integration test suite for {@link VehicleSpecification} and {@link VehicleSummaryView}. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, JpaAuditingConfig.class})
class VehicleSpecificationTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private VehicleRepository vehicleRepository;

    private Agency parisAgency;
    private Agency lyonAgency;
    private Vehicle toyotaCorolla;
    private Vehicle renaultClio;
    private Vehicle bmwX5;

    @BeforeEach
    void setUp() {
        parisAgency = entityManager.persist(
                OrganizationTestFactory.agencyBuilder().useSeed(1).build());
        lyonAgency = entityManager.persist(
                OrganizationTestFactory.agencyBuilder().useSeed(2).build());

        toyotaCorolla = entityManager.persist(InventoryTestFactory.vehicleBuilder()
                .useSeed(1)
                .make("Toyota")
                .model("Corolla")
                .color("Silver")
                .year(2022)
                .category(VehicleCategory.SEDAN)
                .dailyBaseRate(50)
                .status(VehicleStatus.AVAILABLE)
                .kilometersDriven(25_000.0)
                .agency(parisAgency)
                .build());

        renaultClio = entityManager.persist(InventoryTestFactory.vehicleBuilder()
                .useSeed(2)
                .make("Renault")
                .model("Clio")
                .color("Blue")
                .year(2020)
                .category(VehicleCategory.CITY_CAR)
                .dailyBaseRate(35)
                .status(VehicleStatus.RENTED)
                .kilometersDriven(60_000.0)
                .agency(lyonAgency)
                .build());

        bmwX5 = entityManager.persist(InventoryTestFactory.vehicleBuilder()
                .useSeed(3)
                .make("BMW")
                .model("X5")
                .color("Black")
                .year(2024)
                .category(VehicleCategory.SUV)
                .dailyBaseRate(120)
                .status(VehicleStatus.AVAILABLE)
                .kilometersDriven(5_000.0)
                .agency(null)
                .build());

        entityManager.flush();
        entityManager.clear();
    }

    private List<VehicleSummaryView> findMatching(VehicleListFilter filter) {
        return vehicleRepository
                .findBy(
                        VehicleSpecification.matches(filter),
                        q -> q.as(VehicleSummaryView.class).page(PageRequest.of(0, 20)))
                .getContent();
    }

    @Test
    void emptyFilterShouldReturnAllVehicles() {
        var results = findMatching(new VehicleListFilter());

        assertThat(results).hasSize(3);
    }

    @Test
    void searchShouldMatchMakeOrModelCaseInsensitivelyAndTrimWhitespace() {
        var filter = VehicleListFilter.builder().search("  cOrOl ").build();

        var results = findMatching(filter);

        assertThat(results).extracting(v -> v.getId()).containsExactly(toyotaCorolla.getId());
    }

    @Test
    void blankSearchShouldBeIgnored() {
        var filter = VehicleListFilter.builder().search("   ").build();

        assertThat(findMatching(filter)).hasSize(3);
    }

    @Test
    void yearRangeShouldFilterInclusively() {
        var filter = VehicleListFilter.builder().minYear(2021).maxYear(2022).build();

        var results = findMatching(filter);

        assertThat(results).extracting(v -> v.getId()).containsExactly(toyotaCorolla.getId());
    }

    @Test
    void dailyRateRangeShouldFilterInclusively() {
        var filter =
                VehicleListFilter.builder().minDailyRate(35).maxDailyRate(50).build();

        var results = findMatching(filter);

        assertThat(results)
                .extracting(v -> v.getId())
                .containsExactlyInAnyOrder(toyotaCorolla.getId(), renaultClio.getId());
    }

    @Test
    void maxKilometersDrivenShouldFilterInclusively() {
        var filter = VehicleListFilter.builder().maxKilometersDriven(25_000).build();

        var results = findMatching(filter);

        assertThat(results).extracting(v -> v.getId()).containsExactlyInAnyOrder(toyotaCorolla.getId(), bmwX5.getId());
    }

    @Test
    void listFiltersShouldFilterWithInPredicatesAndIgnoreEmptyLists() {
        var filter = VehicleListFilter.builder()
                .categories(List.of(VehicleCategory.SEDAN, VehicleCategory.SUV))
                .statuses(List.of(VehicleStatus.AVAILABLE))
                .makes(List.of("Toyota", "BMW"))
                .models(List.of())
                .colors(List.of("Silver"))
                .build();

        var results = findMatching(filter);

        assertThat(results).extracting(v -> v.getId()).containsExactly(toyotaCorolla.getId());
    }

    @Test
    void agenciesFilterShouldMatchAssignedAgencyIds() {
        var filter = VehicleListFilter.builder()
                .agencies(List.of(lyonAgency.getId()))
                .build();

        var results = findMatching(filter);

        assertThat(results).extracting(v -> v.getId()).containsExactly(renaultClio.getId());
    }

    @Test
    void projectionShouldPopulateAgencyWhenPresentAndNullWhenAbsent() {
        var results = findMatching(new VehicleListFilter());

        var toyotaView = results.stream()
                .filter(v -> v.getId().equals(toyotaCorolla.getId()))
                .findFirst()
                .orElseThrow();
        var bmwView = results.stream()
                .filter(v -> v.getId().equals(bmwX5.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(toyotaView.getDailyBaseRate().value()).isEqualByComparingTo(BigDecimal.valueOf(50));
        assertThat(toyotaView.getAgency()).isNotNull();
        assertThat(toyotaView.getAgency().getId()).isEqualTo(parisAgency.getId());
        assertThat(toyotaView.getAgency().getName()).isEqualTo(parisAgency.getName());
        assertThat(toyotaView.getAgency().getAddress()).isNotNull();
        assertThat(toyotaView.getAgency().getAddress().getCity()).isEqualTo(parisAgency.getCity());
        assertThat(bmwView.getAgency()).isNull();
    }
}
