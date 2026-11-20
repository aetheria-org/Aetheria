package io.hamlook.aetheria.features.profile.impl.collection;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class CollectionData {

    @AllArgsConstructor
    public static class CollData {
        public String item;
        public int level;
        public long curProg,reqProg;

    }

    public List<CollData> collectionsData;
    public CollectionModule.Collection collection;

}
