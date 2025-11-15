    import javax.swing.*;
    import java.awt.*;
    import java.awt.event.*;
    import java.io.File;
    import java.net.URL;
    import java.util.ArrayList;
    import java.util.List;

    // ---------------------------
    // BST Node Class
    // ---------------------------
    class PhotoNode {
        int id;
        String path;
        PhotoNode left, right;

        PhotoNode(int id, String path) {
            this.id = id;
            this.path = path;
        }
    }

    // ---------------------------
    // BST Class
    // ---------------------------
    class PhotoBST {
        private PhotoNode root;

        public void insert(int id, String path) {
            root = insertRec(root, id, path);
        }

        private PhotoNode insertRec(PhotoNode node, int id, String path) {
            if (node == null) return new PhotoNode(id, path);

            if (id < node.id)
                node.left = insertRec(node.left, id, path);
            else if (id > node.id)
                node.right = insertRec(node.right, id, path);
            else
                JOptionPane.showMessageDialog(null, "Duplicate ID: " + id);

            return node;
        }

        public String search(int id) {
            PhotoNode found = searchRec(root, id);
            return found != null ? found.path : null;
        }

        private PhotoNode searchRec(PhotoNode node, int id) {
            if (node == null || node.id == id) return node;

            return id < node.id
                    ? searchRec(node.left, id)
                    : searchRec(node.right, id);
        }

        public List<PhotoNode> getAll() {
            List<PhotoNode> list = new ArrayList<>();
            inorder(root, list);
            return list;
        }

        private void inorder(PhotoNode node, List<PhotoNode> list) {
            if (node != null) {
                inorder(node.left, list);
                list.add(node);
                inorder(node.right, list);
            }
        }
    }

    // ---------------------------
    // MAIN Swing Application
    // ---------------------------
    public class PhotoSorterSwing extends JFrame {

        private PhotoBST bst = new PhotoBST();
        private JPanel galleryPanel;

        public PhotoSorterSwing() {
            setTitle("📸 Photo Sorting App (Swing + BST)");
            setSize(800, 600);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());

            // Top controls
            JPanel controlPanel = new JPanel();
            JTextField idField = new JTextField(10);
            JButton addBtn = new JButton("Add Photo");
            JButton searchBtn = new JButton("Search");
            JButton showAllBtn = new JButton("Show All");

            controlPanel.add(new JLabel("Photo ID:"));
            controlPanel.add(idField);
            controlPanel.add(addBtn);
            controlPanel.add(searchBtn);
            controlPanel.add(showAllBtn);

            add(controlPanel, BorderLayout.NORTH);

            // Gallery panel (scrollable)
            galleryPanel = new JPanel();
            galleryPanel.setLayout(new FlowLayout());
            JScrollPane scrollPane = new JScrollPane(galleryPanel);
            add(scrollPane, BorderLayout.CENTER);

            // ---------------------------
            // Add photo
            // ---------------------------
            addBtn.addActionListener(e -> {
                try {
                    int id = Integer.parseInt(idField.getText());
                    JFileChooser chooser = new JFileChooser();
                    chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg", "png", "jpeg"));

                    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                        File imgFile = chooser.getSelectedFile();
                        bst.insert(id, imgFile.toURI().toString());
                        showAllPhotos();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid ID: must be an integer.");
                }
            });

            // ---------------------------
            // Search photo
            // ---------------------------
            searchBtn.addActionListener(e -> {
                try {
                    int id = Integer.parseInt(idField.getText());
                    String path = bst.search(id);

                    if (path != null)
                        showSinglePhoto(id, path);
                    else
                        JOptionPane.showMessageDialog(this, "Photo ID not found: " + id);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid ID.");
                }
            });

            // ---------------------------
            // Show all photos
            // ---------------------------
            showAllBtn.addActionListener(e -> showAllPhotos());

            setLocationRelativeTo(null);
            setVisible(true);
        }

        // ---------------------------
        // Display thumbnails
        // ---------------------------
        private void showAllPhotos() {
            galleryPanel.removeAll();

            List<PhotoNode> all = bst.getAll();
            if (all.isEmpty()) {
                galleryPanel.add(new JLabel("No photos added."));
            }

            for (PhotoNode node : all) {
                try {
                    ImageIcon icon = new ImageIcon(new URL(node.path));
                    Image scaled = icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH);
                    ImageIcon thumbnail = new ImageIcon(scaled);

                    JLabel label = new JLabel(thumbnail);
                    label.setText("ID: " + node.id);
                    label.setHorizontalTextPosition(JLabel.CENTER);
                    label.setVerticalTextPosition(JLabel.BOTTOM);

                    label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    label.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showSinglePhoto(node.id, node.path);
                        }
                    });

                    galleryPanel.add(label);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            galleryPanel.revalidate();
            galleryPanel.repaint();
        }

        // ---------------------------
        // Display enlarged photo
        // ---------------------------
        private void showSinglePhoto(int id, String path) {
            JFrame preview = new JFrame("Photo ID: " + id);
            preview.setSize(600, 500);

            try {
                ImageIcon icon = new ImageIcon(new URL(path));
                Image scaled = icon.getImage().getScaledInstance(500, 400, Image.SCALE_SMOOTH);
                JLabel imgLabel = new JLabel(new ImageIcon(scaled));

                preview.add(imgLabel);
            } catch (Exception e) {
                e.printStackTrace();
            }

            preview.setLocationRelativeTo(null);
            preview.setVisible(true);
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(PhotoSorterSwing::new);
        }
    }