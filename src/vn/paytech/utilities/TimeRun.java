package vn.paytech.utilities;

import java.util.Date;

public class TimeRun {
	protected long startTime = 0;
	protected long runTime = 0;
	
	
	public void start(){
		startTime = (new Date()).getTime();
	}
	
	public void end(){
		runTime = (new Date()).getTime() - startTime;
	}
	
	
	public long getStartTime() {
		return startTime;
	}
	public void setStartTime(long start) {
		this.startTime = start;
	}
	public long getRunTime() {
		return runTime;
	}
	public void setRunTime(long runTime) {
		this.runTime = runTime;
	}
	
	
}
