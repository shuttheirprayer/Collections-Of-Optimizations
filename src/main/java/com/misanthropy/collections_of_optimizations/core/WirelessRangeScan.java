package com.misanthropy.collections_of_optimizations.core;

public final class WirelessRangeScan {
    private int depth;
    private Object host;
    private Object grid;
    private boolean checkedLocal;
    private boolean checkedRemote;
    private Double local;
    private Double remote;

    public void enter(Object owner) {
        host = ++depth == 1 ? owner : null;
    }

    public void leave() {
        if (--depth == 0) {
            host = null;
            grid = null;
            checkedLocal = checkedRemote = false;
            local = remote = null;
        }
    }

    public boolean active(Object owner) {
        return host == owner;
    }

    public boolean known(Object network, boolean sameDimension) {
        if (grid != network) {
            grid = network;
            checkedLocal = checkedRemote = false;
        }
        return sameDimension ? checkedLocal : checkedRemote;
    }

    public Double result(boolean sameDimension) {
        return sameDimension ? local : remote;
    }

    public void record(boolean sameDimension, Double override) {
        if (sameDimension) {
            checkedLocal = true;
            local = override;
        } else {
            checkedRemote = true;
            remote = override;
        }
    }
}
