# CrowdPulse – backend prototype
 
Counts the people in a camera frame. Uploading an image to `frames/` in the S3 bucket
triggers a Java Lambda, which asks Amazon Rekognition how many people it contains and
logs the count and timing.
 
```
image → S3 frames/ → CrowdCounterFunction → Rekognition DetectLabels → count in CloudWatch Logs
```
 
## Files
 
- `template.yaml` – AWS SAM template: S3 bucket, Lambda, permissions, S3 trigger
- `CrowdCounterFunction/` – Java 21 Lambda (`CrowdCounterHandler`, `PeopleCounter`) and JUnit tests
 
## Requirements
 
Java 21+, Maven, AWS SAM CLI, AWS CLI signed in (`aws login --profile crowdpulse`).
Deploy to a Region with Rekognition, e.g. `eu-west-1`.
 
## Test, build and deploy
 
```bash
cd CrowdCounterFunction && mvn test && cd ..
sam build
sam deploy            # first time: sam deploy --guided --region eu-west-1 --profile crowdpulse
```
 
## Try it
 
```bash
aws s3 cp crowd.jpg s3://<FramesBucketName>/frames/crowd.jpg
sam logs --stack-name crowdpulse-proto -n CrowdCounterFunction --tail
```
 
Images must be real JPEG or PNG files or else they will be rejected.
 
## Clean up
 
```bash
aws s3 rm s3://<FramesBucketName> --recursive
sam delete --stack-name crowdpulse-proto
```
 