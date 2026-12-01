import java.util.*;
/** Deterministic cargo/planning regressions; called by the native AnyLogic test model. */
public class RailCargoTests {
    static int assertions;
    public static void check(boolean ok, String message) {
        assertions++; if(!ok) throw new IllegalStateException("TEST FAILED: "+message);
    }
    static void near(double actual,double expected,String message) {
        check(Math.abs(actual-expected)<1e-7,message+": "+actual+" != "+expected);
    }
    static void rejects(Runnable action,String message) {
        boolean rejected=false;
        try {action.run();} catch(IllegalArgumentException ex) {rejected=true;}
        check(rejected,message);
    }
    public static class Car {
        final double length;
        Car(double length){this.length=length;}
        public double getLength(){return length;}
    }
    public static class Train {
        final Car[] cars;
        Train(Car...cars){this.cars=cars;}
        public int size(){return cars.length;}
        public Car getCar(int i){return cars[i];}
    }
    static RailCargo.Plan plan(Train t,boolean load,boolean roll,boolean forward) {
        return new RailCargo.Plan(t,"coal",load,roll,forward,3600,0,1);
    }
    public static int run() {
        assertions=0;
        for(boolean load:new boolean[]{false,true})
        for(boolean roll:new boolean[]{false,true})
        for(boolean forward:new boolean[]{false,true}) {
            Car loco=new Car(20),a=new Car(10),wrong=new Car(15),b=new Car(12);
            Train train=new Train(loco,a,wrong,b);
            RailCargo.setLocomotive(loco);
            RailCargo.setCargo(a,"coal",50,100);
            RailCargo.setCargo(wrong,"coke",75,100);
            RailCargo.setCargo(b,load?"":"coal",load?0:100,100);
            RailCargo.Plan p=plan(train,load,roll,forward);
            check(p.eligible==2,"two eligible cars");
            check(p.steps.size()==(roll?4:2),"correct service steps");
            near(p.length,57,"mixed car lengths");
            if(roll) near(p.speed,0.12,"automatic safe speed uses shortest service time");
            double total=0;
            for(RailCargo.Step step:p.steps) {
                double half=step.apply(0.5,"coal",load);
                near(half,step.quantity/2,"partial cargo transfer");
                near(step.apply(0.25,"coal",load),0,"progress cannot move backward");
                total+=half+step.apply(1,"coal",load);
                near(step.apply(1,"coal",load),0,"completion is idempotent");
            }
            near(total,150,"mass conserved");
            near(RailCargo.state(a).amount,load?100:0,"partial car final amount");
            near(RailCargo.state(b).amount,load?100:0,"full/empty car final amount");
            near(RailCargo.state(wrong).amount,75,"incompatible cargo unchanged");
            check(plan(train,load,roll,forward).eligible==0,"repeated station is a no-op");
            check(RailCargo.state(a)==RailCargo.state(new Train(a).getCar(0)),"cargo survives recoupling");
            RailCargo.Plan opposite=plan(train,!load,roll,!forward);
            check(opposite.eligible==2,"opposite operation selects same cars");
            p.validateFootprint(100,1,1000);p.validateFootprint(100,-1,1000);
            rejects(()->p.validateFootprint(980,1,1000),"positive overflow rejected");
            rejects(()->p.validateFootprint(20,-1,1000),"negative overflow rejected");
        }
        Car a=new Car(10);Train t=new Train(a);RailCargo.setCargo(a,"coal",100,100);
        rejects(()->new RailCargo.Plan(t,"coal",false,true,true,3600,1,1),"unsafe fixed crawl speed rejected");
        rejects(()->new RailCargo.Plan(t,"coal",false,false,true,0,0,1),"zero transfer rate rejected");
        rejects(()->new RailCargo.Plan(t,"",false,false,true,3600,0,1),"blank commodity rejected");
        rejects(()->RailCargo.setCargo(a,"coal",101,100),"overfull cargo rejected");
        rejects(()->RailCargo.setCargo(a,"coal",Double.NaN,100),"NaN amount rejected");
        rejects(()->RailCargo.setCargo(a,"coal",1,0),"zero capacity rejected");
        rejects(()->RailCargo.setCargo(a,"",1,100),"missing loaded commodity rejected");
        rejects(()->new RailCargo.Plan(t,"coal",false,true,true,3600,-1,1),"negative speed rejected");
        rejects(()->new RailCargo.Plan(t,"coal",false,true,true,Double.POSITIVE_INFINITY,0,1),"infinite rate rejected");
        RailCargo.Plan empty=plan(new Train(),false,true,true);check(empty.eligible==0,"empty train is a no-op");
        Car zero=new Car(0);rejects(()->plan(new Train(zero),false,false,true),"zero car length rejected");
        RailCargo.Plan reverse=plan(t,false,false,false);
        near(reverse.target(100,-1,false),95,"reverse car centre");
        near(reverse.target(100,-1,true),90,"reverse car trailing edge");
        near(reverse.target(100,1,false),105,"forward car centre");
        return assertions;
    }
    public static void main(String[] args) {
        System.out.println("PASS: "+run()+" cargo/planning assertions (Java only; not an AnyLogic engine run)");
    }
}
