package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/8/22
 * @作者 : huangboran
 * @类描述 : 矢量附件
 **/
public class Attach {
    private String name;
    private String path;
    private String time;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Attach)) return false;
        Attach attach = (Attach) o;
        return Objects.equals(name, attach.name) && Objects.equals(path, attach.path) && Objects.equals(time, attach.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, path, time);
    }

    @Override
    public String toString() {
        return "Sketch{" +
                "name='" + name + '\'' +
                ", path='" + path + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
