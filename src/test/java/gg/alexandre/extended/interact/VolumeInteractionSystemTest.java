package gg.alexandre.extended.interact;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VolumeInteractionSystemTest {
    private Store<EntityStore> store;
    private Store<ChunkStore> sections;
    private ChunkStore chunkStore;
    private Ref<ChunkStore> sectionRef;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setup() {
        store = mock(Store.class);
        sections = mock(Store.class);
        chunkStore = mock(ChunkStore.class);
        sectionRef = mock(Ref.class);
        EntityStore entityStore = mock(EntityStore.class);
        World world = mock(World.class);
        when(store.getExternalData()).thenReturn(entityStore);
        when(entityStore.getWorld()).thenReturn(world);
        when(world.getChunkStore()).thenReturn(chunkStore);
        when(chunkStore.getStore()).thenReturn(sections);
        when(sectionRef.isValid()).thenReturn(true);
    }

    @ParameterizedTest
    @CsvSource({"1, 600, 35, 0, 18, 1", "-0.1, -0.1, -32.1, -1, -1, -2"})
    void usesAllThreeSectionCoordinatesWithFlooring(double x, double y, double z, int sx, int sy, int sz) {
        when(chunkStore.getChunkSectionReference(sx, sy, sz)).thenReturn(sectionRef);
        when(sections.getArchetype(sectionRef)).thenReturn(Archetype.empty());

        assertTrue(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(x, y, z)));
    }

    @Test
    void rejectsLoadedButNonTickingSection() {
        when(chunkStore.getChunkSectionReference(0, 1, 0)).thenReturn(sectionRef);
        when(sections.getArchetype(sectionRef)).thenReturn(
                Archetype.of(ChunkStore.REGISTRY.getNonTickingComponentType()));

        assertFalse(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(0, 32, 0)));
    }

    @Test
    void doesNotUseAnotherHeightInTheSameColumn() {
        when(chunkStore.getChunkSectionReference(0, 1, 0)).thenReturn(sectionRef);
        when(sections.getArchetype(sectionRef)).thenReturn(Archetype.empty());

        assertTrue(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(0, 32, 0)));
        assertFalse(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(0, 64, 0)));
    }

    @Test
    void rejectsUnloadedSection() {
        assertFalse(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(0, 32, 0)));
    }

    @Test
    void rejectsInvalidSectionReference() {
        when(chunkStore.getChunkSectionReference(0, 1, 0)).thenReturn(sectionRef);
        when(sectionRef.isValid()).thenReturn(false);

        assertFalse(VolumeInteractionSystem.isSectionTicking(store, new Vector3d(0, 32, 0)));
    }
}
