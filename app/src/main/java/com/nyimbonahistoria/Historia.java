package com.nyimbonahistoria;

public class Historia {
    private final int    number;
    private final String mwandishi;
    private final String maelezo;

    public Historia(int number, String mwandishi, String maelezo) {
        this.number    = number;
        this.mwandishi = mwandishi;
        this.maelezo   = maelezo;
    }

    public int    getNumber()    { return number; }
    public String getMwandishi() { return mwandishi; }
    public String getMaelezo()   { return maelezo; }
}