package com.minibank.bankinganalytics;

import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    // Catatan: di sini pakai secret key untuk signing dan verifikasi. Harus panjang, minimal 32 karakter untuk HS256
    // Di production, ini wajib disimpan di environment variable, bukan hardcoded
    private static final String SECRET = "ini-adalah-secret-key-yang-harusnya-ditaruh-di-env-tapi-sementara-di-sini-dulu-gapapa";

    // Token berlaku 24 jam
    private static final long EXPIRATION_MS = 1000 * 60 * 60 * 24;

    // Konversi string SECRET ke object SecretKey yang dipakai library jjwt
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    // Generate token baru dari username
    public String generateToken(String username) {
        return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
            .signWith(getSigningKey())
            .compact();
    }

    // Ambil semua claims/payload dari token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    // Ambil username dari token
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Cek expired token
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // Validasi token signature dan expire
    public boolean isTokenValid(String token, String username) {
        return extractUsername(token).equals(username) && !isTokenExpired(token);
    }
}
