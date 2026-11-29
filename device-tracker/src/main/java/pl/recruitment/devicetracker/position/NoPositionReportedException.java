package pl.recruitment.devicetracker.position;

public class NoPositionReportedException extends RuntimeException {

    public NoPositionReportedException(String deviceIdentifier) {
        super("Device '%s' has not reported any position yet".formatted(deviceIdentifier));
    }
}
