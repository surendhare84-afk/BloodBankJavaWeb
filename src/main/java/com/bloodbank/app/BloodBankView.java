package com.bloodbank.app;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;

@Route("")
@PageTitle("LifeLine | Blood Bank")
public class BloodBankView extends VerticalLayout {
    private final BloodBankService service;
    private final AdminSettings admin;
    private static final String[] GROUPS={"A+","A-","B+","B-","AB+","AB-","O+","O-"};
    private boolean loggedIn(){return Boolean.TRUE.equals(VaadinSession.getCurrent().getAttribute("admin"));}

    public BloodBankView(BloodBankService service, AdminSettings admin) {
        this.service=service; this.admin=admin;
        setSizeFull(); setPadding(false); setSpacing(false);
        getStyle().set("background","#f7f8fc").set("color","#202536");
        add(header());
        showHome();
    }
    private HorizontalLayout header(){
        H2 logo=new H2("♥ LifeLine");
        logo.getStyle().set("color","#c62842").set("margin","0");
        Button home=new Button("Home",e->showHome());
        Button stock=new Button("Blood stock",e->showStock());
        Button request=new Button("Request blood",e->showRequest());
        Button donor=new Button("Become a donor",e->showDonor());
        Button adminBtn=new Button(loggedIn()?"Admin dashboard":"Admin login",e->{if(loggedIn())showAdmin();else showLogin();});
        HorizontalLayout nav=new HorizontalLayout(home,stock,request,donor,adminBtn);
        nav.setAlignItems(Alignment.CENTER); nav.setWrap(true);
        HorizontalLayout bar=new HorizontalLayout(logo,nav);
        bar.setWidthFull(); bar.setPadding(true); bar.setAlignItems(Alignment.CENTER);
        bar.expand(logo); bar.getStyle().set("background","white").set("border-bottom","1px solid #e7e9ef");
        return bar;
    }
    private void reset(){removeAll(); add(header());}
    private void showHome(){
        reset();
        H1 title=new H1("Every drop can save a life.");
        title.getStyle().set("font-size","clamp(2rem,5vw,3.4rem)").set("max-width","760px");
        Paragraph sub=new Paragraph("Connect blood donors, patients and hospitals. Find blood availability and send a request.");
        sub.getStyle().set("font-size","1.1rem").set("max-width","650px").set("color","#667085");
        Button donate=new Button("Register as donor",e->showDonor()); donate.addClassName("primary");
        Button need=new Button("Request blood",e->showRequest());
        HorizontalLayout actions=new HorizontalLayout(donate,need); actions.setWrap(true);
        VerticalLayout hero=new VerticalLayout(new Span("BLOOD BANK MANAGEMENT SYSTEM"),title,sub,actions);
        hero.setPadding(true); hero.setWidthFull(); hero.getStyle().set("padding","clamp(24px,7vw,80px)").set("background","linear-gradient(120deg,#fff0f2,#ffffff)");
        H2 section=new H2("Live blood availability");
        Grid<BloodStock> grid=stockGrid();
        add(hero,new H3("Our purpose"),new Paragraph("A simple place to register donors, maintain blood stock and track patient requests."),section,grid);
    }
    private Grid<BloodStock> stockGrid(){
        Grid<BloodStock> grid=new Grid<>(); grid.addColumn(BloodStock::getBloodGroup).setHeader("Blood group");
        grid.addColumn(BloodStock::getUnits).setHeader("Available units");
        grid.setItems(service.stock()); grid.setHeight("280px"); return grid;
    }
    private void showStock(){reset();add(pageTitle("Blood stock","Current available units by blood group."),stockGrid());}
    private void showDonor(){
        reset(); add(pageTitle("Become a blood donor","Register your details and add donated units to the stock."));
        TextField name=new TextField("Full name"); TextField phone=new TextField("Phone number");
        ComboBox<String> group=groups(); IntegerField units=new IntegerField("Units donated"); units.setMin(1); units.setValue(1);
        Button save=new Button("Register donor",e->run(()->{service.addDonor(name.getValue(),phone.getValue(),group.getValue(),units.getValue()==null?0:units.getValue());Notification.show("Donor registered and stock updated.");showDonor();}));
        FormLayout form=new FormLayout(name,phone,group,units); form.setMaxWidth("650px");
        add(form,save);
    }
    private void showRequest(){
        reset(); add(pageTitle("Request blood","Submit a request. The admin team will review availability."));
        TextField name=new TextField("Patient name"); TextField hospital=new TextField("Hospital");
        ComboBox<String> group=groups(); IntegerField units=new IntegerField("Units required"); units.setMin(1); units.setValue(1);
        Button send=new Button("Submit request",e->run(()->{service.submitRequest(name.getValue(),hospital.getValue(),group.getValue(),units.getValue()==null?0:units.getValue());Notification.show("Request submitted successfully.");showRequest();}));
        FormLayout form=new FormLayout(name,hospital,group,units); form.setMaxWidth("650px");
        add(form,send);
    }
    private void showLogin(){
        reset(); add(pageTitle("Admin login","Sign in to manage donors, patients and requests."));
        TextField user=new TextField("Username"); PasswordField pass=new PasswordField("Password");
        Button login=new Button("Sign in",e->{if(admin.valid(user.getValue(),pass.getValue())){VaadinSession.getCurrent().setAttribute("admin",true);Notification.show("Signed in.");showAdmin();}else Notification.show("Invalid username or password.");});
        FormLayout form=new FormLayout(user,pass);form.setMaxWidth("420px");add(form,login);
    }
    private void showAdmin(){
        if(!loggedIn()){showLogin();return;}
        reset(); add(pageTitle("Admin dashboard","Manage records and process requests."));
        Button logout=new Button("Log out",e->{VaadinSession.getCurrent().setAttribute("admin",false);showHome();});
        Button addPatient=new Button("Register patient",e->showPatientForm());
        Button addDonor=new Button("Add donor",e->showDonor());
        Grid<Donor> dg=new Grid<>();dg.addColumn(Donor::getName).setHeader("Donor");dg.addColumn(Donor::getPhone).setHeader("Phone");dg.addColumn(Donor::getBloodGroup).setHeader("Group");dg.addColumn(Donor::getUnitsDonated).setHeader("Units");dg.setItems(service.donors());
        Grid<Patient> pg=new Grid<>();pg.addColumn(Patient::getName).setHeader("Patient");pg.addColumn(Patient::getHospital).setHeader("Hospital");pg.addColumn(Patient::getBloodGroup).setHeader("Group");pg.setItems(service.patients());
        Grid<BloodRequest> rg=new Grid<>();rg.addColumn(BloodRequest::getPatientName).setHeader("Patient");rg.addColumn(BloodRequest::getHospital).setHeader("Hospital");rg.addColumn(BloodRequest::getBloodGroup).setHeader("Group");rg.addColumn(BloodRequest::getUnits).setHeader("Units");rg.addColumn(BloodRequest::getStatus).setHeader("Status");
        rg.addComponentColumn(r->{HorizontalLayout buttons=new HorizontalLayout();if("PENDING".equals(r.getStatus())){buttons.add(new Button("Approve",e->run(()->{service.approve(r.getId());showAdmin();})),new Button("Reject",e->run(()->{service.reject(r.getId());showAdmin();})));}return buttons;}).setHeader("Action");
        rg.setItems(service.requests());rg.setHeight("350px");
        add(new HorizontalLayout(addPatient,addDonor,logout),new H3("Blood stock"),stockGrid(),new H3("Donors"),dg,new H3("Patients"),pg,new H3("Blood requests"),rg);
    }
    private void showPatientForm(){
        reset();add(pageTitle("Register patient","Admin-only patient registration."));
        TextField name=new TextField("Patient name"),phone=new TextField("Phone"),hospital=new TextField("Hospital");
        ComboBox<String> group=groups();
        Button save=new Button("Save patient",e->run(()->{service.addPatient(name.getValue(),phone.getValue(),hospital.getValue(),group.getValue());showAdmin();}));
        FormLayout form=new FormLayout(name,phone,hospital,group);form.setMaxWidth("650px");add(form,save,new Button("Back",e->showAdmin()));
    }
    private Component pageTitle(String title,String description){H2 h=new H2(title);Paragraph p=new Paragraph(description);p.getStyle().set("color","#667085");VerticalLayout box=new VerticalLayout(h,p);box.setPadding(true);box.setSpacing(false);return box;}
    private ComboBox<String> groups(){ComboBox<String> box=new ComboBox<>("Blood group");box.setItems(List.of(GROUPS));box.setPlaceholder("Select blood group");return box;}
    private void run(Runnable action){try{action.run();}catch(Exception ex){Notification.show(ex.getMessage()==null?"Something went wrong":ex.getMessage(),5000,Notification.Position.MIDDLE);}}
}
