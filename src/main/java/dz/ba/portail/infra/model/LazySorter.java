package dz.ba.portail.infra.model;

import java.util.Comparator;

import org.primefaces.model.SortOrder;

import dz.ba.portail.model.User;

public class LazySorter implements Comparator<User>{

	private String sortField;
    private SortOrder sortOrder;

    public LazySorter(String sortField, SortOrder sortOrder) {
        this.sortField = sortField;
        this.sortOrder = sortOrder;
    }
	@Override
	public int compare(User o1, User o2) {
		// TODO Auto-generated method stub
		try {
			Object value1=o1.getClass().getField(sortField).get(o1);
			Object value2=o2.getClass().getField(sortField).get(o2);
			int value= ((Comparable<Object>)value1).compareTo(value2);
			return SortOrder.ASCENDING.equals(sortOrder) ? value : -1 * value;
		}catch(Exception e) {
            throw new RuntimeException(e);
        }
		//return 0;
	}
	public String getSortField() {
		return sortField;
	}
	public void setSortField(String sortField) {
		this.sortField = sortField;
	}
	public SortOrder getSortOrder() {
		return sortOrder;
	}
	public void setSortOrder(SortOrder sortOrder) {
		this.sortOrder = sortOrder;
	}

}
