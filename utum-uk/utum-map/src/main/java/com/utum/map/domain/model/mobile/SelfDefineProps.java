package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/12/18
 * @作者 : huangboran
 * @类描述 :
 **/
public class SelfDefineProps {
    private String mName;
    private String mValue;

    public String getmName() {
        return mName;
    }

    public void setmName(String mName) {
        this.mName = mName;
    }

    public String getmValue() {
        return mValue;
    }

    public void setmValue(String mValue) {
        this.mValue = mValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SelfDefineProps that = (SelfDefineProps) o;
        return Objects.equals(mName, that.mName) && Objects.equals(mValue, that.mValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mName, mValue);
    }

    @Override
    public String toString() {
        return "SelfDefineProps{" +
                "mName='" + mName + '\'' +
                ", mValue='" + mValue + '\'' +
                '}';
    }
}
