package br.com.exemplo.nfiq2api.dto;

public class GetNfiq2Response {

    private int score;
    private int width;
    private int height;
    private int fingerPosition;
    private String guid;
    private String version;
    private String openCvVersion;

    public GetNfiq2Response(int score, int width, int height, int fingerPosition, String guid, String version, String openCvVersion) {
        this.score = score;
        this.width = width;
        this.height = height;
        this.fingerPosition = fingerPosition;
        this.guid = guid;
        this.version = version;
        this.openCvVersion = openCvVersion;
    }

    public int getScore() {
        return score;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getFingerPosition() {
        return fingerPosition;
    }

    public String getGuid() {
        return guid;
    }

    public String getVersion() {
        return version;
    }

    public String getOpenCvVersion() {
        return openCvVersion;
    }
}
