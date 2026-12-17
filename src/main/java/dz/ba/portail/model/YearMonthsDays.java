package dz.ba.portail.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class YearMonthsDays implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1997365462232801182L;

	public int year;
	public Map<String, List<Integer> > monthDay;
	public YearMonthsDays() {
		super();
		// TODO Auto-generated constructor stub
	}
	public YearMonthsDays(int year, Map<String, List<Integer>> monthDay) {
		super();
		this.year = year;
		this.monthDay = monthDay;
	}
	
}
