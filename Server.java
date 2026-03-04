import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.net.*;

public  class Server  implements ActionListener {


    //GUI Components
    JTextField textField;                                           //Input field for sending messages
    static JPanel chatPanel;                                               //Main panel that holds chat messages
    static Box vertical = Box.createVerticalBox();                  //Vertical box to stack message
    static JFrame f = new JFrame();                                 //Main Frame
    static DataOutputStream dout;                                   //To send messages to client
    static JScrollPane scrollPane;                                  //To make the chat scrollable
    static JLabel fieldLabel;                                       //To show label "User is typing..."

    //Constructor
    Server(){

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

        //Close window when back is clicked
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

        //Profile picture
        ImageIcon i4 = new ImageIcon(ClassLoader.getSystemResource("images/Person2.png"));
        Image i5 = i4.getImage().getScaledInstance(50,50,Image.SCALE_DEFAULT);
        ImageIcon i6 = new ImageIcon(i5);
        JLabel profile = new JLabel(i6);
        profile.setBounds(40,10, 50, 50);
        p1.add(profile);

        //"Video icon" picture
        ImageIcon i7 = new ImageIcon(ClassLoader.getSystemResource("images/video.png"));
        Image i8 = i7.getImage().getScaledInstance(30,30,Image.SCALE_DEFAULT);
        ImageIcon i9 = new ImageIcon(i8);
        JLabel video = new JLabel(i9);
        video.setBounds(300,20, 30, 30);
        p1.add(video);

        //"Phone icon" picture
        ImageIcon i10 = new ImageIcon(ClassLoader.getSystemResource("images/phone.png"));
        Image i11 = i10.getImage().getScaledInstance(35,30,Image.SCALE_DEFAULT);
        ImageIcon i12 = new ImageIcon(i11);
        JLabel phone = new JLabel(i12);
        phone.setBounds(360,20, 35, 30);
        p1.add(phone);

        //"Morevert icon" picture
        ImageIcon i13 = new ImageIcon(ClassLoader.getSystemResource("./images/3icon.png"));
        Image i14 = i13.getImage().getScaledInstance(10,25,Image.SCALE_DEFAULT);
        ImageIcon i15 = new ImageIcon(i14);
        JLabel morevert = new JLabel(i15);
        morevert.setBounds(410,20, 10, 30);
        p1.add(morevert);

        //Displays the name of the person
        JLabel name = new JLabel("Harold");
        name.setBounds(110,15,100,18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Times New Roman", Font.PLAIN,24));
        p1.add(name);

        //Display status i.e. active, inactive
        JLabel status = new JLabel("Active Now");
        status.setBounds(110,45,100,18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("Times New Roman", Font.PLAIN,14));
        p1.add(status);

        //Chat panel
        chatPanel = new JPanel();
        chatPanel.setLayout(new BorderLayout());
        
        //Creating a vertical box and adding it to the chat panel
        vertical = Box.createVerticalBox();
        chatPanel.add(vertical,BorderLayout.PAGE_START);

        //Scroll pane for chat panel
        scrollPane = new JScrollPane(chatPanel);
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
                checkSignal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                checkSignal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }

            //Sends signal to client
            private void checkSignal(){
                String text = textField.getText();

                //Try-catch block to catch any IOException
                try{
                    if(text.trim().length()>0){
                        dout.writeUTF("TYPING");                    //Sends typing signal to client
                    }
                    else{
                        dout.writeUTF("NOT_TYPING");                //Sends not typing signal to client
                    }
                }
                catch(IOException ex){
                    ex.printStackTrace();
                }
            }
        });


        //Label to show "User is typing..."
        fieldLabel = new JLabel();
        chatPanel.add(fieldLabel,BorderLayout.PAGE_END);                   //Adding it to the chat panel


        //Creating "Send" Button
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
        f.setLocation(200, 50);
        f.getContentPane().setBackground(Color.WHITE);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    }



    public static void main(String[] args) {

            new Server();

            try{
                ServerSocket skt = new ServerSocket(6001);                      //Creating a server socket that Listens to port 6001
                Socket s = skt.accept();                                            // Accept Client connection
                while(true){
                    DataInputStream din = new DataInputStream(s.getInputStream());
                    dout = new DataOutputStream(s.getOutputStream()); //send

                    while(true){
                        String input = din.readUTF();

                        boolean typingSignal = input.equals("TYPING") || input.equals("NOT_TYPING");
                        //Check if user is typing or not and updates the fieldLabel
                        if(input.equals("TYPING")){
                            fieldLabel.setText("User is typing......");
                        }
                        //Don't display anything if user isn't typing
                        else if(input.equals("NOT_TYPING")) {
                            fieldLabel.setText("");
                        }
                        //Otherwise, show the actual message
                        if(!typingSignal){
                            JPanel panel = formatLabel(input);
                            JPanel left = new JPanel(new BorderLayout());
                            left.add(panel, BorderLayout.LINE_START);
                            vertical.add(left);


                            chatPanel.revalidate();
                            chatPanel.repaint();
                            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());
                        }
                    }
                }
            }
            catch(Exception e){
                e.printStackTrace();
            }


    }
    @Override
    public void actionPerformed(ActionEvent e) {
        try{
            String out = textField.getText();

            //Calling formatLabel method
            JPanel p2 = formatLabel(out);
            //Creating a right JPanel and adding it to p2 panel.
            JPanel right = new JPanel(new BorderLayout());
            right.add(p2, BorderLayout.LINE_END);
            //Adding the vertical box inside the right panel and make sure there is a gap of 15 pixel.
            vertical.add(right);
            vertical.add(Box.createVerticalStrut(15));

            //Ensures the text field is cleared
            textField.setText("");
            //Send message to client
            dout.writeUTF(out);

            chatPanel.revalidate();
            chatPanel.repaint();
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());


        }catch (IOException p){
            p.printStackTrace();
        }
    }

    //Format message panel with label and real time.
    public static JPanel formatLabel(String out){

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        //label properties
        JLabel label = new JLabel("<html><p style = \"width: 150px\">" + out + "</p></html>");
        label.setFont(new Font("Times new Roman", Font.PLAIN,16));
        label.setForeground(Color.white);
        label.setBackground(new Color(67,90,100));
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(15,15,15,50));                  //Adding padding on each side of the label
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


