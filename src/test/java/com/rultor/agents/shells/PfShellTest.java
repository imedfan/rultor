/*
 * SPDX-FileCopyrightText: Copyright (c) 2009-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.rultor.agents.shells;

import com.jcabi.xml.XMLDocument;
import com.rultor.spi.Profile;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.cactoos.text.Joined;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link PfShell}.
 *
 * @since 1.0
 */
final class PfShellTest {

    /**
     * PfShell.key() closes the asset stream after reading the key.
     * @throws Exception In case of error.
     */
    @Test
    void closesAssetStreamAfterReadingKey() throws Exception {
        final Profile profile = Mockito.mock(Profile.class);
        Mockito.when(profile.read()).thenReturn(
            new XMLDocument(
                new Joined(
                    "",
                    "<p><entry key='ssh'>",
                    "<entry key='key'>id_rsa</entry>",
                    "</entry></p>"
                ).asString()
            )
        );
        final InputStream stream = Mockito.spy(
            new ByteArrayInputStream("the-key".getBytes(StandardCharsets.UTF_8))
        );
        Mockito.when(profile.assets()).thenReturn(
            Collections.singletonMap("id_rsa", stream)
        );
        MatcherAssert.assertThat(
            "private key should be read from the asset stream",
            new PfShell(profile, "localhost", 22, "rultor", "fallback").key(),
            Matchers.is("the-key")
        );
        Mockito.verify(stream).close();
    }

    /**
     * PfShell.key() fails when the configured key asset is missing.
     * @throws Exception In case of error.
     */
    @Test
    void failsWhenKeyAssetIsMissing() throws Exception {
        final Profile profile = Mockito.mock(Profile.class);
        Mockito.when(profile.read()).thenReturn(
            new XMLDocument(
                new Joined(
                    "",
                    "<p><entry key='ssh'>",
                    "<entry key='key'>id_rsa</entry>",
                    "</entry></p>"
                ).asString()
            )
        );
        Mockito.when(profile.assets()).thenReturn(
            Collections.<String, InputStream>emptyMap()
        );
        Assertions.assertThrows(
            Profile.ConfigException.class,
            () -> new PfShell(profile, "localhost", 22, "rultor", "fallback").key()
        );
    }

    /**
     * PfShell.key() falls back to the provided key when none is configured.
     * @throws Exception In case of error.
     */
    @Test
    void fallsBackToProvidedKey() throws Exception {
        final Profile profile = Mockito.mock(Profile.class);
        Mockito.when(profile.read()).thenReturn(new XMLDocument("<p/>"));
        MatcherAssert.assertThat(
            "key() should return the constructor key when none is configured",
            new PfShell(profile, "localhost", 22, "rultor", "fallback-key").key(),
            Matchers.is("fallback-key")
        );
    }
}
