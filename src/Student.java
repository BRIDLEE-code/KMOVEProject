public class Student {
    private String name;
    private int age;
    private String school;
    private String jobStatus;
    private String batch; // kmove 기수

    public Student(String name, int age, String school, String jobStatus, String batch) {
        this.name = name;
        this.age = age;
        this.school = school;
        this.jobStatus = jobStatus;
        this.batch = batch;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
    
    public String getSchool() {
        return school;
    }

    public String getJobStatus() {
        return jobStatus;
    }
    
    public String getBatch() {
    	return batch;
    }

    @Override
    public String toString() {
        return batch + " | " + name + " / " + age + "세 / " + school + " / " + jobStatus;
    }
}
