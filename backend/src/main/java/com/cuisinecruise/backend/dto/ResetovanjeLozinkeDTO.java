package com.cuisinecruise.backend.dto;

public record ResetovanjeLozinkeDTO(
        String token,
        String novaLozinka,
        String potvrdaNoveLozinke
) {
}
