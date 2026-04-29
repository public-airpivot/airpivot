package com.adderwave.airpivot.web.util;

/**
 * 상품 공유 단축 URL 용 결정적 인코더/디코더.
 * productId 를 62진수 7자리 코드(base62)로 변환하며, 곱셈 스크램블링으로 순차적 id 가
 * 코드에 드러나지 않도록 한다. 곱셈 상수 P 는 CYCLE(62^7)과 서로소라 modular inverse 로
 * 역변환이 가능하므로, DB 에 매핑을 저장하지 않고도 /s/{code} 요청을 productId 로 복원할 수 있다.
 */
public final class ShareCodec {

    private static final char[] ALPH =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    private static final long BASE = ALPH.length; // 62
    private static final int CODE_LENGTH = 7;
    private static final long CYCLE = pow(BASE, CODE_LENGTH); // 62^7 ≈ 3.5조

    // 62 = 2 * 31. 982451653 은 소수이고 2 도 31 도 아니므로 CYCLE 과 서로소.
    private static final long P = 982451653L;
    private static final long P_INV = modInverse(P, CYCLE);

    private ShareCodec() {}

    public static String encode(long productId) {
        if (productId < 0) productId = Math.abs(productId);
        long v = (productId % CYCLE) * P % CYCLE;
        char[] buf = new char[CODE_LENGTH];
        for (int i = CODE_LENGTH - 1; i >= 0; i--) {
            buf[i] = ALPH[(int) (v % BASE)];
            v /= BASE;
        }
        return new String(buf);
    }

    /** 디코딩 성공 시 productId, 형식이 맞지 않으면 -1. */
    public static long decode(String code) {
        if (code == null || code.length() != CODE_LENGTH) return -1;
        long v = 0;
        for (int i = 0; i < CODE_LENGTH; i++) {
            int idx = indexOf(code.charAt(i));
            if (idx < 0) return -1;
            v = v * BASE + idx;
        }
        return v * P_INV % CYCLE;
    }

    private static int indexOf(char c) {
        for (int i = 0; i < ALPH.length; i++) if (ALPH[i] == c) return i;
        return -1;
    }

    private static long pow(long base, int exp) {
        long r = 1;
        for (int i = 0; i < exp; i++) r *= base;
        return r;
    }

    private static long modInverse(long a, long m) {
        long[] r = extGcd(floorMod(a, m), m);
        if (r[0] != 1) throw new IllegalStateException("modInverse 존재하지 않음 (not coprime)");
        return floorMod(r[1], m);
    }

    private static long floorMod(long a, long m) {
        long r = a % m;
        return r < 0 ? r + m : r;
    }

    private static long[] extGcd(long a, long b) {
        if (b == 0) return new long[]{a, 1, 0};
        long[] r = extGcd(b, a % b);
        return new long[]{r[0], r[2], r[1] - (a / b) * r[2]};
    }
}
