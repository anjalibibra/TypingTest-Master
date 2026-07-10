package com.typingtest.model;

public class TypingResult {

    private int    id;
    private int    userId;
    private int    wpm;
    private double accuracy;
    private int    errors;
    private double timeTaken;
    private String keyErrors;
    private String testedAt;

    public TypingResult() {}

    public int    getId()                { return id; }
    public void   setId(int id)          { this.id = id; }
    public int    getUserId()            { return userId; }
    public void   setUserId(int u)       { this.userId = u; }
    public int    getWpm()               { return wpm; }
    public void   setWpm(int w)          { this.wpm = w; }
    public double getAccuracy()          { return accuracy; }
    public void   setAccuracy(double a)  { this.accuracy = a; }
    public int    getErrors()            { return errors; }
    public void   setErrors(int e)       { this.errors = e; }
    public double getTimeTaken()         { return timeTaken; }
    public void   setTimeTaken(double t) { this.timeTaken = t; }
    public String getKeyErrors()         { return keyErrors; }
    public void   setKeyErrors(String k) { this.keyErrors = k; }
    public String getTestedAt()          { return testedAt; }
    public void   setTestedAt(String t)  { this.testedAt = t; }
}