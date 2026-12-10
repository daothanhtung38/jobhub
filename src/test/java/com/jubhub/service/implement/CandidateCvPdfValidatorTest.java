package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CandidateCvPdfValidatorTest {
    private final CandidateCvPdfValidator validator = new CandidateCvPdfValidator("5MB");

    @Test
    void acceptsPdfAndKeepsOnlyTheFileName() throws IOException {
        byte[] bytes = createPdf(false);
        var result = validator.validate(multipart("C:\\fakepath\\My CV.PDF", bytes));

        assertThat(result.fileName()).isEqualTo("My CV.PDF");
        assertThat(result.bytes()).isEqualTo(bytes);
    }

    @Test
    void acceptsPdfWithALeadingNewline() throws IOException {
        byte[] bytes = createPdf(false, (byte) '\n');

        assertThat(validator.validate(multipart("cv.pdf.pdf", bytes)).bytes()).isEqualTo(bytes);
    }

    @Test
    void rejectsSignatureAfterNonWhitespace() throws IOException {
        var file = multipart("cv.pdf", createPdf(false, (byte) 'x'));
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE));
    }

    @Test
    void rejectsAHeaderWithoutAPdfDocument() {
        byte[] bytes = "%PDF-1.7\ninvalid content".getBytes(StandardCharsets.US_ASCII);
        assertThatThrownBy(() -> validator.validate(multipart("cv.pdf", bytes)))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT));
    }

    @Test
    void rejectsEncryptedPdf() throws IOException {
        var file = multipart("cv.pdf", createPdf(true));
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT));
    }

    private MockMultipartFile multipart(String name, byte[] bytes) {
        return new MockMultipartFile("file", name, "application/pdf", bytes);
    }

    private byte[] createPdf(boolean encrypted, byte... prefix) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            if (encrypted) {
                document.protect(new StandardProtectionPolicy("owner", "reader", new AccessPermission()));
            }
            output.write(prefix);
            document.save(output);
            return output.toByteArray();
        }
    }
}
