package Departments;

// TEMP stand-in
public class Department {
    //private final String departmentId;
    //private final String departmentName;

    private final String Id;
    private String name;
    private static int departmentCount=0;

    public Department(String name) {
        this.name = name;
        this.Id=generateDepId();
        departmentCount++;
    }
    
    public Department(String Id, String name)
    {
        this.Id=Id;
        this.name=name;
        if(getIntegerId(Id)>departmentCount)
            departmentCount=getIntegerId(Id);
    }
    
    public static String generateDepId()
    {
        String Id="Dep-"+departmentCount;
        return Id;
    }

    public String getId() {
        return Id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static void setDepartmentCount(int departmentCount) {
        Department.departmentCount = departmentCount;
    }
    
    public String getDepartmentId() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        return Id;
    }
    public String getDepartmentName()
    {
        return name;
    }
    
    public static int getIntegerId(String Id)
    {
        if(Id==null)
        {
            return -1;
        }
        String[] splitId=Id.trim().split("-");
        int integerId =Integer.parseInt(splitId[1]);
        return integerId;
    }
    
    
}
