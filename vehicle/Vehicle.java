// Parallel Inheritance Hierarchies: setiap menambah jenis Vehicle,
// kita juga harus menambah Maintenance class baru.
 
abstract class Vehicle {
    abstract void drive();
}
class Car extends Vehicle { void drive() { System.out.println("Mengemudi mobil"); } }
class Motorcycle extends Vehicle { void drive() { System.out.println("Mengendarai motor"); } }
class Truck extends Vehicle { void drive() { System.out.println("Mengemudi truk"); } }
 
abstract class Maintenance {
    abstract void performMaintenance();
}
class CarMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis mobil"); } }
class MotorcycleMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis motor"); } }
class TruckMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis truk"); } }
 
class ParallelVehicle {
    public static void main(String[] args) {
        Vehicle v = new Car();
        Maintenance m = new CarMaintenance();

        v.drive();
        m.performMaintenance();
    }
}
