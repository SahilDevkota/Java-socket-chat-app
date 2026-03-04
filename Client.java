import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public  class Client  implements ActionListener {

    JTextField textField;                                           //Input field for sending messages
    static JPanel a1;                                                 //Main panel that holds chat messages
    static Box vertical = Box.createVerticalBox();                     //Vertical box to stack message
    static DataOutputStream dout;                                         //To send message to client
    static JFrame f = new JFrame();                                      //Main Frame
    static JLabel fieldLabel;                                           //To show label "User is typing....."
    static JScrollPane scrollPane;                                      //To make the chat scrollable


    //Constructor
    Client(){


        f.setLayout(null);

        //Top panel for header
        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7,94,84));
        p1.setBounds(0,0,450,70);
        p1.setLayout(null);
        f.add(p1);

        //Back button image
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("images/3.png"));
        Image i2 = i1.getImage().getScaledInstance(25,25,Image.SCALE_DEFAULT);
        ImageIcon i3 = new ImageIcon(i2);
        JLabel back = new JLabel(i3);
        back.setBounds(5,20, 25, 25);
        p1.add(back);


        //Close the window when back is clicked
        back.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.exit(0);
            }

            @Override
            public void mousePressed(MouseEvent e) {

            }

            @Override
            public void mouseReleased(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });

        //To add Profile picture
        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("images/dp1.png"));
        Image i5 = i4.getImage().getScaledInstance(50,50,Image.SCALE_DEFAULT);
        ImageIcon i6 = new ImageIcon(i5);
        JLabel profile = new JLabel(i6);
        profile.setBounds(40,10, 50, 50);
        p1.add(profile);

        //To add "video icon" picture
        ImageIcon i7 = new ImageIcon(ClassLoader.getSystemResource("images/video.png"));
        Image i8 = i7.getImage().getScaledInstance(30,30,Image.SCALE_DEFAULT);
        ImageIcon i9 = new ImageIcon(i8);
        JLabel video = new JLabel(i9);
        video.setBounds(300,20, 30, 30);
        p1.add(video);

        //To add "phone icon" picture
        ImageIcon i10 = new ImageIcon(ClassLoader.getSystemResource("images/phone.png"));
        Image i11 = i10.getImage().getScaledInstance(35,30,Image.SCALE_DEFAULT);
        ImageIcon i12 = new ImageIcon(i11);
        JLabel phone = new JLabel(i12);
        phone.setBounds(360,20, 35, 30);
        p1.add(phone);

        //To add "morevert icon" picture
        ImageIcon i13 = new ImageIcon(ClassLoader.getSystemResource("images/3icon.png"));
        Image i14 = i13.getImage().getScaledInstance(10,25,Image.SCALE_DEFAULT);
        ImageIcon i15 = new ImageIcon(i14);
        JLabel morevert = new JLabel(i15);
        morevert.setBounds(410,20, 10, 30);
        p1.add(morevert);

        //To display the name of the person
        JLabel name = new JLabel("Olivia");
        name.setBounds(110,15,100,18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Times New Roman", Font.PLAIN,24));
        p1.add(name);

        //To display status i.e. active, inactive
        JLabel status = new JLabel("Active Now");
        status.setBounds(110,45,100,18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("Times New Roman", Font.PLAIN,14));
        p1.add(status);

        //Chat panel
        a1 = new JPanel(new BorderLayout());
        a1.setBounds(5,75,440,570);

        //Creating a vertical box and adding to the chat panel
        vertical = Box.createVerticalBox();
        a1.add(vertical,BorderLayout.PAGE_START);

        //Scroll pane for chat panel
        scrollPane = new JScrollPane(a1);
        scrollPane.setBounds(5,75,440,570);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        f.add(scrollPane);

        //TextField to take user input
        textField = new JTextField();
        textField.setBounds(5,655,310,30);
        textField.setFont(new Font("Timer New Roman",Font.PLAIN,20));
        f.add(textField);





        //Detects typing in the text field
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                sendMsg();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sendMsg();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }

            //Sends Message to server
            public void sendMsg(){
                try{
                    String text = textField.getText();
                    if(text.trim().length()>0){
                        dout.writeUTF("TYPING");            //Sends typing signal to server
                    }
                    else{
                        dout.writeUTF("NOT_TYPING");        //Sends not typing signal to server
                    }
                }catch(IOException ex){
                    ex.printStackTrace();
                }

            }
        });

        //Creating a label to show "User is typing..."
        fieldLabel = new JLabel();
        a1.add(fieldLabel,BorderLayout.PAGE_END);

        //Creating a send button
        JButton button = new JButton("Send");
        button.setBounds(320,655,123,40);
        button.setBackground(new Color(7,94,84));
        button.setForeground(Color.WHITE);
        button.addActionListener(this);
        button.setFont(new Font("Timer New Roman", Font.PLAIN,18));
        f.add(button);



        //Frame properties
        f.setSize(450,700);
        f.setUndecorated(true);
        f.setVisible(true);
        f. setLocation(800, 50);
        f.getContentPane().setBackground(Color.WHITE);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);







    }



    public static void main(String[] args) {

        new Client();
        try{
            Socket s = new Socket("localhost",6001);
            DataInputStream din = new DataInputStream(s.getInputStream()); //recieve
            dout = new DataOutputStream(s.getOutputStream());       //send

            while(true){
                String msg = din.readUTF();

                boolean typingSignal = msg.equals("TYPING") || msg.equals("NOT_TYPING");

                //Checks if the user is typing
                if(msg.equals("TYPING")){
                    fieldLabel.setText("User is typing....");
                }else if(msg.equals("NOT_TYPING")){
                    fieldLabel.setText("");
                }

                //Show the actual message
                if(!typingSignal) {
                    JPanel panel = formatLabel(msg);
                    JPanel left = new JPanel(new BorderLayout());
                    left.add(panel, BorderLayout.LINE_START);
                    vertical.add(left);

                    vertical.add(Box.createVerticalStrut(15));
                    a1.add(vertical, BorderLayout.PAGE_START);

                    f.revalidate();
                    f.repaint();

                }
            }

        }catch(Exception e){
            e.printStackTrace();
        }






    }
    @Override
    public void actionPerformed(ActionEvent e) {

        try {
            String out = textField.getText();

            //Calling formatLabel method
            JPanel p2 = formatLabel(out);
            //Creating a right JPanel and adding it to p2 panel.
            a1.setLayout(new BorderLayout());

            JPanel right = new JPanel(new BorderLayout());
            right.add(p2, BorderLayout.LINE_END);
            //Adding the vertical box inside the right panel and make sure there is a gap of 15 pixel.
            vertical.add(right);
            vertical.add(Box.createVerticalStrut(15));
            a1.add(vertical, BorderLayout.PAGE_START);

            //Send message to client
            dout.writeUTF(out);

            //Ensure the text field is cleared
            textField.setText("");

            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());


            f.validate();
            f.invalidate();
            f.repaint();
        }
        catch(IOException o){
            o.printStackTrace();
        }
    }

    public static JPanel formatLabel(String out){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        //Label properties
        JLabel label = new JLabel("<html><p style = \"width: 150px\">" + out + "</p></html>");
        label.setFont(new Font("Times new Roman", Font.PLAIN,16));
        label.setBackground(new Color(37,211,102));
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(15,15,15,50));
        panel.add(label);

        //Adding timestamp below message
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

        JLabel time = new JLabel();
        time.setText( sdf.format(cal.getTime()));
        panel.add(time);
        return panel;
    }


}


