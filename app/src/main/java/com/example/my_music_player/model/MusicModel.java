package com.example.my_music_player.model;

public class MusicModel {

    private String name;
    private int songResId;

    public MusicModel(String name, int songResId) {
        this.name = name;
        this.songResId = songResId;
    }

    public String getName() {
        return name;
    }

    public int getSongResId() {
        return songResId;
    }
}
