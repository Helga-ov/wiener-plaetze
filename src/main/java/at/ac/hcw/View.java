// Wiener Plätze
// -------------------------
// Elisabeth, Olha, Aldaska, Elena, Lorenz
// 11.12.2026
// -------------------------

// ============= PACKAGES AND IMPORTS =============
package at.ac.hcw;

public class View {
    /** The View Class provides the graphical
     * user interface. This class only interacts
     * with the controller, but not with the model directly.*/                    
    
    // ============= Variables =============
    private Controller controller;

    // ============= Constructor ===========
    public View(Controller controller) {
        this.controller = controller;
    }
    
    // ============= Methods =============== 
    public void test (){
        System.out.println("Test from the View.");
    }

}
