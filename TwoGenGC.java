package com.example.learn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeSet;

class Obj implements Comparable<Obj> {
    boolean couldRec;
    int objectId;
    int cnt;

    public Obj(int objectId) {
        this.objectId = objectId;
        this.cnt = 0;
        this.couldRec = false;
    }

    @Override
    public String toString() {
        return String.format("{couldRec:%b, objectId:%d, cnt:%d}", couldRec, objectId, cnt);
    }

    @Override
    public int compareTo(Obj other) {
        if (cnt == other.cnt) {
            return other.objectId - objectId;
        }
        return other.cnt - cnt;
    }
}

class GCSystem {
    private HashMap<Integer, Obj> young;
    private HashMap<Integer, Obj> old;
    int youngSize = 0;

    public GCSystem(int youngSize) {
        this.youngSize = youngSize;
        this.young = new HashMap<>();
        this.old = new HashMap<>();
    }

    public void createObject(int objectId) {
        young.put(objectId, new Obj(objectId));
        if (young.size() >= youngSize) {
            manualGC(0);
        }
    }

    public void markObjects(int[] objectIds) {
        for (int markObjectId : objectIds) {
            Obj targetObj = young.get(markObjectId);
            if (targetObj == null) {
                targetObj = old.get(markObjectId);
            }
            targetObj.couldRec = true;
        }
    }

    public void manualGC(int generation) {
        // 此处有个易错点，遍历过程中删除元素可能导致问题，需要使用安全的方法删除。
        // 本次使用复制keySet遍历复制对象方法。
        if (generation == 0) {
            for (Integer objId : new ArrayList<Integer>(young.keySet())) {
                Obj curObj = young.get(objId);
                curObj.cnt += 1;
                if (curObj.couldRec) {
                    young.remove(objId);
                } else if (curObj.cnt >= 2) {
                    // 此处易错 ，使用两个if 导致一个标记可以回收的对象从young回收却被加入老年代
                    old.put(objId, curObj);
                    young.remove(objId);
                }
            }
        } else {
            for (Integer objId : new ArrayList<Integer>(old.keySet())) {
                Obj curObj = old.get(objId);
                curObj.cnt += 1;
                if (old.get(objId).couldRec) {
                    old.remove(objId);
                }
            }
        }
    }

    public int[] getLiveObjects(int generation) {
        int[] result;
        int i = 0;
        if (generation == 0) {
            result = new int[young.size()];
            for (Obj curObj : young.values().stream().sorted().toList()) {
                result[i] = curObj.objectId;
                i += 1;
            }
        } else {
            result = new int[old.size()];
            for (Obj curObj : old.values().stream().sorted().toList()) {
                result[i] = curObj.objectId;
                i += 1;
            }
        }
        return result;
    }
}

public class Solution {
}
