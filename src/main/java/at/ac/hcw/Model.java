// Wiener Plätze
// -------------------------
// Elisabeth, Olha, Aldaska, Elena, Lorenz
// 11.12.2026
// -------------------------

// ============= PACKAGES AND IMPORTS =============
package at.ac.hcw;

public class Model {
    /** The Model Class handles the connection to 
     * the open data databank. This class only interacts
     * with the controller, but not with the view directly.*/                    
    
    // ============= Variables =============
    private Controller controller;

    // ============= Constructor ===========
    public Model (Controller controller){
        this.controller = controller;
    }

          
    // ============= Methods =============== 
    public void test (){
        System.out.println("Test from the Model.");
    }
}
