package com.crowdpulse;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.lambda.runtime.events.models.s3.S3EventNotification.S3EventNotificationRecord;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsFeatureName;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsRequest;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsResponse;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsSettings;
import software.amazon.awssdk.services.rekognition.model.GeneralLabelsSettings;
import software.amazon.awssdk.services.rekognition.model.Image;
import software.amazon.awssdk.services.rekognition.model.S3Object;

/**
 * Lambda entry point. Triggered by S3 whenever a frame is uploaded to frames/.
 *
 * For each uploaded frame it:
 *   1. works out which bucket and file triggered it,
 *   2. asks Rekognition to find people in that image (Rekognition reads the
 *      image straight from S3, so the frame never passes through this code),
 *   3. counts them with PeopleCounter,
 *   4. logs the result as one line of JSON (visible in CloudWatch Logs).
 */
public class CrowdCounterHandler implements RequestHandler<S3Event, String> {

    // Created once when the Lambda container starts and reused for every
    // invocation after that - much faster than creating a client each time.
    private static final RekognitionClient REKOGNITION = RekognitionClient.builder()
            .httpClientBuilder(UrlConnectionHttpClient.builder())
            .build();

    private final float minConfidence =
            Float.parseFloat(System.getenv().getOrDefault("MIN_CONFIDENCE", "60"));

    @Override
    public String handleRequest(S3Event event, Context context) {
        LambdaLogger logger = context.getLogger();
        int totalPeople = 0;

        for (S3EventNotificationRecord record : event.getRecords()) {
            String bucket = record.getS3().getBucket().getName();
            // S3 URL-encodes file names in events (e.g. spaces become '+')
            String key = URLDecoder.decode(record.getS3().getObject().getKey(), StandardCharsets.UTF_8);

            long start = System.currentTimeMillis();
            DetectLabelsResponse response = REKOGNITION.detectLabels(buildRequest(bucket, key));
            long rekognitionMs = System.currentTimeMillis() - start;

            int people = PeopleCounter.countPeople(response.labels(), minConfidence);
            totalPeople += people;

            logger.log(String.format(
                    "{\"event\":\"frame_counted\",\"bucket\":\"%s\",\"key\":\"%s\",\"people\":%d,"
                            + "\"minConfidence\":%.0f,\"rekognitionMs\":%d}%n",
                    bucket, key, people, minConfidence, rekognitionMs));
        }

        return "Counted " + totalPeople + " people";
    }

    /** Asks Rekognition for the "Person" label only, with one bounding box per person. */
    private DetectLabelsRequest buildRequest(String bucket, String key) {
        return DetectLabelsRequest.builder()
                .image(Image.builder()
                        .s3Object(S3Object.builder().bucket(bucket).name(key).build())
                        .build())
                .minConfidence(minConfidence)
                .features(DetectLabelsFeatureName.GENERAL_LABELS)
                .settings(DetectLabelsSettings.builder()
                        .generalLabels(GeneralLabelsSettings.builder()
                                .labelInclusionFilters(PeopleCounter.PERSON_LABEL)
                                .build())
                        .build())
                .build();
    }
}
