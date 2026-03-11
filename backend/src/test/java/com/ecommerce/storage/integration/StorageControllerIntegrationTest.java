package com.ecommerce.storage.integration;

import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
import com.ecommerce.support.NoopEmailConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.HttpWaitStrategy;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.servlet.multipart.max-file-size=15MB",
        "spring.servlet.multipart.max-request-size=15MB"
    }
)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopEmailConfig.class})
@Testcontainers
class StorageControllerIntegrationTest {

    @Container
    static GenericContainer<?> minioContainer = new GenericContainer<>("minio/minio:latest")
        .withExposedPorts(9000)
        .withEnv("MINIO_ROOT_USER", "minioadmin")
        .withEnv("MINIO_ROOT_PASSWORD", "minioadmin")
        .withCommand("server", "/data")
        .waitingFor(new HttpWaitStrategy()
            .forPort(9000)
            .forPath("/minio/health/live")
            .withStartupTimeout(Duration.ofSeconds(60)));

    @Autowired MockMvc mockMvc;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
        registry.add("jwt.public-key",  TestJwtConfig::publicKeyPem);
        registry.add("minio.endpoint",   () -> "http://localhost:" + minioContainer.getMappedPort(9000));
        registry.add("minio.access-key", () -> "minioadmin");
        registry.add("minio.secret-key", () -> "minioadmin");
        registry.add("minio.bucket",     () -> "uploads");
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor adminJwt() {
        return user("admin").roles("ADMIN");
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor buyerJwt() {
        return user("buyer").roles("BUYER");
    }

    private MockMultipartFile jpegFile() {
        return new MockMultipartFile(
            "file", "photo.jpg", "image/jpeg",
            new byte[1024]
        );
    }

    // ── POST /files ───────────────────────────────────────────────────────────

    @Test
    void uploadShouldReturn201ForAdmin() throws Exception {
        mockMvc.perform(multipart("/files")
                .file(jpegFile())
                .with(adminJwt()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.fileKey").isNotEmpty())
            .andExpect(jsonPath("$.data.publicUrl").isNotEmpty());
    }

    @Test
    void uploadShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(multipart("/files")
                .file(jpegFile()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void uploadShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(multipart("/files")
                .file(jpegFile())
                .with(buyerJwt()))
            .andExpect(status().isForbidden());
    }

    @Test
    void uploadShouldReturn422ForInvalidContentType() throws Exception {
        MockMultipartFile pdfFile = new MockMultipartFile(
            "file", "doc.pdf", "application/pdf", new byte[1024]
        );

        mockMvc.perform(multipart("/files")
                .file(pdfFile)
                .with(adminJwt()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("INVALID_FILE_TYPE"));
    }

    @Test
    void uploadShouldReturn422WhenFileIsOversized() throws Exception {
        byte[] oversized = new byte[10 * 1024 * 1024 + 1];
        MockMultipartFile bigFile = new MockMultipartFile(
            "file", "big.jpg", "image/jpeg", oversized
        );

        mockMvc.perform(multipart("/files")
                .file(bigFile)
                .with(adminJwt()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("FILE_TOO_LARGE"));
    }

    @Test
    void uploadShouldGenerateUniqueKeyPerUpload() throws Exception {
        MvcResult r1 = mockMvc.perform(multipart("/files").file(jpegFile()).with(adminJwt()))
            .andExpect(status().isCreated())
            .andReturn();
        MvcResult r2 = mockMvc.perform(multipart("/files").file(jpegFile()).with(adminJwt()))
            .andExpect(status().isCreated())
            .andReturn();

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        String key1 = mapper.readTree(r1.getResponse().getContentAsString()).get("data").get("fileKey").asText();
        String key2 = mapper.readTree(r2.getResponse().getContentAsString()).get("data").get("fileKey").asText();

        assertThat(key1).isNotEqualTo(key2);
    }

    // ── DELETE /files/{key} ───────────────────────────────────────────────────

    @Test
    void deleteShouldReturn204ForAdmin() throws Exception {
        // first upload
        MvcResult upload = mockMvc.perform(multipart("/files").file(jpegFile()).with(adminJwt()))
            .andExpect(status().isCreated())
            .andReturn();

        String key = new com.fasterxml.jackson.databind.ObjectMapper()
            .readTree(upload.getResponse().getContentAsString())
            .get("data").get("fileKey").asText();

        mockMvc.perform(delete("/files/" + key).with(adminJwt()))
            .andExpect(status().isNoContent());
    }

    @Test
    void deleteShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(delete("/files/some-key.jpg"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(delete("/files/some-key.jpg").with(buyerJwt()))
            .andExpect(status().isForbidden());
    }

    @Test
    void deleteShouldReturn404WhenKeyDoesNotExist() throws Exception {
        mockMvc.perform(delete("/files/nonexistent-key-uuid.jpg").with(adminJwt()))
            .andExpect(status().isNotFound());
    }
}
