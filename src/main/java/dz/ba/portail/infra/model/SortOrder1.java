package dz.ba.portail.infra.model;

/**
 * Created by azzouz belattar on 10/10/20.
 */
public enum SortOrder1 {

    ASCENDING, DESCENDING, UNSORTED;

    public boolean isAscending() {
        return ASCENDING.equals(this);
    }
}
