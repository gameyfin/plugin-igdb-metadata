package org.gameyfin.plugins.metadata.igdb

import org.junit.jupiter.api.Test
import proto.Collection
import proto.Game
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IgdbMetadataProviderTest {
    private val provider = IgdbPlugin.IgdbMetadataProvider()

    @Test
    fun `maps multiple collection names to trimmed distinct series`() {
        val game = Game.newBuilder()
            .setSlug("portal-2")
            .setName("Portal 2")
            .addCollections(Collection.newBuilder().setName(" Portal "))
            .addCollections(Collection.newBuilder().setName("Portal"))
            .addCollections(Collection.newBuilder().setName("The Orange Box"))
            .addCollections(Collection.newBuilder().setName("   "))
            .build()

        val metadata = provider.toGameMetadata(game, null)

        assertEquals(setOf("Portal", "The Orange Box"), metadata.series)
        assertEquals("portal-2", metadata.originalId)
        assertEquals("Portal 2", metadata.title)
    }

    @Test
    fun `missing or blank collections leave series unavailable`() {
        val missing = Game.newBuilder().setName("Portal").build()
        val blank = missing.toBuilder().addCollections(Collection.newBuilder().setName(" ")).build()

        assertNull(provider.toGameMetadata(missing, null).series)
        assertNull(provider.toGameMetadata(blank, null).series)
    }
}
