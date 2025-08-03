package com.harakki.uni.server.software.cw01;

public class Storage {

    Integer data;

    public Storage() {
        this.data = 42;
    }

    public Storage(Integer data) {
        this.data = data;
    }

    public int get() {
        return data;
    }

    @Override
    public String toString() {
        return "Storage{" +
                "data=" + data +
                '}';
    }

}
