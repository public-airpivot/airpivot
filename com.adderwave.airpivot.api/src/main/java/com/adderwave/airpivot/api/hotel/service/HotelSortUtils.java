package com.adderwave.airpivot.api.hotel.service;

import com.adderwave.airpivot.api.hotel.entity.HotelInfo;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public final class HotelSortUtils {

    private static final Collator NAME_COLLATOR = Collator.getInstance(Locale.KOREAN);

    static {
        NAME_COLLATOR.setStrength(Collator.PRIMARY);
    }

    private HotelSortUtils() {
    }

    public static Comparator<HotelInfo> hotelDisplayNameComparator(boolean desc) {
        Comparator<HotelInfo> comparator = (left, right) ->
                compareNames(resolveDisplayName(left), resolveDisplayName(right));
        if (desc) {
            comparator = comparator.reversed();
        }
        return comparator.thenComparing(HotelInfo::getHotelCode, Comparator.nullsLast(Comparator.naturalOrder()));
    }

    public static String resolveDisplayName(HotelInfo hotel) {
        if (hotel == null) {
            return null;
        }
        String preferred = normalize(hotel.getNameKo());
        if (preferred != null) {
            return preferred;
        }
        return normalize(hotel.getNameEn());
    }

    private static int compareNames(String left, String right) {
        if (left == null) {
            return right == null ? 0 : 1;
        }
        if (right == null) {
            return -1;
        }
        int bucketCompare = Integer.compare(sortBucket(left), sortBucket(right));
        if (bucketCompare != 0) {
            return bucketCompare;
        }
        int compare;
        synchronized (NAME_COLLATOR) {
            compare = NAME_COLLATOR.compare(left, right);
        }
        if (compare != 0) {
            return compare;
        }
        return left.compareToIgnoreCase(right);
    }

    private static int sortBucket(String value) {
        int codePoint = value.codePointAt(0);
        if (Character.isLetter(codePoint)) {
            return 0;
        }
        if (Character.isDigit(codePoint)) {
            return 1;
        }
        return 2;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().replaceAll("\\s+", " ");
        return trimmed.isEmpty() ? null : trimmed;
    }
}
