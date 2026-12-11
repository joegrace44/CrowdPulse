package com.crowdpulse;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import software.amazon.awssdk.services.rekognition.model.Instance;
import software.amazon.awssdk.services.rekognition.model.Label;

/** Unit tests for PeopleCounter - no AWS account or network needed. */
class PeopleCounterTest {

    private static Instance personWithConfidence(float confidence) {
        return Instance.builder().confidence(confidence).build();
    }

    @Test
    void countsEveryPersonInstance() {
        Label person = Label.builder()
                .name("Person")
                .instances(personWithConfidence(99f), personWithConfidence(85f), personWithConfidence(72f))
                .build();

        assertEquals(3, PeopleCounter.countPeople(List.of(person), 60f));
    }

    @Test
    void ignoresPeopleBelowTheConfidenceThreshold() {
        Label person = Label.builder()
                .name("Person")
                .instances(personWithConfidence(95f), personWithConfidence(40f))
                .build();

        assertEquals(1, PeopleCounter.countPeople(List.of(person), 60f));
    }

    @Test
    void ignoresLabelsThatAreNotPeople() {
        Label car = Label.builder()
                .name("Car")
                .instances(personWithConfidence(99f))
                .build();

        assertEquals(0, PeopleCounter.countPeople(List.of(car), 60f));
    }

    @Test
    void returnsZeroWhenNothingIsDetected() {
        assertEquals(0, PeopleCounter.countPeople(List.of(), 60f));
        assertEquals(0, PeopleCounter.countPeople(null, 60f));
    }
}
