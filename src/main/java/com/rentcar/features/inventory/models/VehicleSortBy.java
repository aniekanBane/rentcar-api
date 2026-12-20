package com.rentcar.features.inventory.models;

import com.rentcar.domain.inventory.Vehicle;

/** Defines the sorting options for listings {@link Vehicle vehicles}. */
public enum VehicleSortBy {
    DEFAULT {
        @Override
        public String toString() {
            return "Default (Newest -> Oldest)";
        }
    },
    DAILY_RATE_ASC {
        @Override
        public String toString() {
            return "Daily Rate (Ascending)";
        }
    },
    DAILY_RATE_DESC {
        @Override
        public String toString() {
            return "Daily Rate (Descending)";
        }
    },
    YEAR_ASC {
        @Override
        public String toString() {
            return "Year (Ascending)";
        }
    },
    YEAR_DESC {
        @Override
        public String toString() {
            return "Year (Descending)";
        }
    },
    KILOMETRAGE_ASC {
        @Override
        public String toString() {
            return "Kilometrage (Ascending)";
        }
    },
    KILOMETRAGE_DESC {
        @Override
        public String toString() {
            return "Kilometrage (Descending)";
        }
    },
}
