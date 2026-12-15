// Wiener Plätze
// -------------------------
// Elisabeth, Olha, Aldaska, Elena, Lorenz
// 11.12.2026
// -------------------------

// ============= PACKAGES AND IMPORTS =============
package at.ac.hcw;

public class Controller {
    /** The Controller Class acts as a control unit
     *  between the view and the model.*/                    
    
    // ============= Variables =============
    private View view;
    private Model model;

    // ============= Constructor ===========
    public Controller(){
        this.view = new View(this);
        this.model = new Model(this);
    }
          
    // ============= Methods =============== 
    public void start(){
        /** This Method starts the main window of the 
         * graphical user interface. */
        System.out.println("First print from Controller.");
        model.test();
        view.test();
    }

}
