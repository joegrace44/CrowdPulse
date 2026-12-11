package com.crowdpulse;

import java.util.List;

import software.amazon.awssdk.services.rekognition.model.Instance;
import software.amazon.awssdk.services.rekognition.model.Label;

/**
 * Turns Rekognition's label results into a head count.
 *
 * Rekognition returns a "Person" label, and inside it one "instance" (with a
 * bounding box) for every person it found. The number of instances is the
 * number of people. Kept separate from the Lambda handler, and free of any AWS
 * calls, so it can be unit-tested on its own.
 */
public final class PeopleCounter {

    static final String PERSON_LABEL = "Person";

    private PeopleCounter() {
        // utility class - not meant to be instantiated
    }

    /**
     * Counts the people in a set of Rekognition labels.
     *
     * @param labels        the labels returned by DetectLabels (may be null or empty)
     * @param minConfidence ignore people Rekognition is less sure of than this (0-100)
     * @return the number of people found
     */
    public static int countPeople(List<Label> labels, float minConfidence) {
        if (labels == null) {
            return 0;
        }
        int count = 0;
        for (Label label : labels) {
            if (!PERSON_LABEL.equals(label.name())) {
                continue;                       // not a person - ignore
            }
            for (Instance person : label.instances()) {
                Float confidence = person.confidence();
                if (confidence != null && confidence >= minConfidence) {
                    count++;
                }
            }
        }
        return count;
    }
}
