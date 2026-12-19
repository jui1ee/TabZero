package com.tabzero.tag;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TagServiceNameTest {

    @Test
    void trimsAndCollapsesWhitespace() {
        assertThat(TagService.normalizeName("  machine   learning  ")).isEqualTo("machine learning");
    }

    @Test
    void handlesNullAndBlank() {
        assertThat(TagService.normalizeName(null)).isEmpty();
        assertThat(TagService.normalizeName("   ")).isEmpty();
    }

    @Test
    void preservesInternalCase() {
        assertThat(TagService.normalizeName("JavaScript")).isEqualTo("JavaScript");
    }
}
