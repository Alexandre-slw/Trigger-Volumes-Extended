package gg.alexandre.extended;

import com.hypixel.hytale.builtin.triggervolumes.effect.TriggerEventType;
import com.hypixel.hytale.codec.ExtraInfo;
import gg.alexandre.extended.effects.CommandEffect;
import gg.alexandre.extended.effects.PressInteractionEffect;
import org.bson.BsonDocument;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class TriggerEventsTest {
    @BeforeAll
    static void registerEvents() {
        TriggerExtendedPlugin.setupTriggerEvents();
    }

    @Test
    void registrationIsIdempotentAndPreservesEventIdentity() {
        TriggerEventType press = TriggerEventType.valueOf("PRESS");
        TriggerEventType command = TriggerEventType.valueOf("COMMAND");
        int count = TriggerEventType.values().size();

        TriggerExtendedPlugin.setupTriggerEvents();

        assertSame(press, TriggerEventType.valueOf("PRESS"));
        assertSame(command, TriggerEventType.valueOf("COMMAND"));
        assertEquals(count, TriggerEventType.values().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"PRESS", "COMMAND"})
    void customEventsRoundTripThroughTheNativeEffectCodec(String event) {
        CommandEffect effect = CommandEffect.CODEC.decode(
                BsonDocument.parse("{\"Event\":\"" + event + "\",\"Command\":\"help\"}"), new ExtraInfo());

        assertNotNull(effect);
        assertSame(TriggerEventType.valueOf(event), effect.getEventType());
        assertEquals(event, CommandEffect.CODEC.encode(effect, new ExtraInfo()).asDocument().getString("Event").getValue());
    }

    @Test
    void newPressEffectDefaultsToPress() {
        assertSame(TriggerEventType.valueOf("PRESS"), new PressInteractionEffect().getEventType());
    }

    @Test
    void missingEventDefaultsToPressWhenDecoding() {
        PressInteractionEffect effect = PressInteractionEffect.CODEC.decode(new BsonDocument(), new ExtraInfo());

        assertNotNull(effect);
        assertSame(TriggerEventType.valueOf("PRESS"), effect.getEventType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"PRESS", "COMMAND", "ENTER"})
    void decodingPreservesTheConfiguredInteractionEvent(String event) {
        PressInteractionEffect effect = PressInteractionEffect.CODEC.decode(
                BsonDocument.parse("{\"Event\":\"" + event + "\"}"), new ExtraInfo());

        assertNotNull(effect);
        assertSame(TriggerEventType.valueOf(event), effect.getEventType());
        assertEquals(event, PressInteractionEffect.CODEC.encode(effect, new ExtraInfo()).asDocument().getString("Event").getValue());
    }
}
