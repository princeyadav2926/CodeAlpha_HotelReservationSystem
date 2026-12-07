package com.hotelreservation.ui;

import com.hotelreservation.model.Payment;
import com.hotelreservation.model.Reservation;
import com.hotelreservation.model.Room;
import com.hotelreservation.service.BookingManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Modern Java Swing graphical user interface for the Hotel Reservation System.
 * Provides Welcome Dashboard, Room Listing & Availability, New Booking Form,
 * Payment Simulation, Reservation Details, and Booking History views.
 */
public class HotelReservationGUI extends JFrame {

    // Card names for navigation
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_ROOMS = "ROOMS";
    private static final String CARD_BOOKING = "BOOKING";
    private static final String CARD_DETAILS = "DETAILS";
    private static final String CARD_PAYMENTS = "PAYMENTS";
    private static final String CARD_HISTORY = "HISTORY";

    // Modern color palette
    private static final Color SIDEBAR_BG = new Color(24, 34, 56);
    private static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    private static final Color SIDEBAR_HOVER = new Color(38, 52, 82);
    private static final Color APP_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color SUCCESS_GREEN = new Color(16, 185, 129);
    private static final Color WARNING_AMBER = new Color(217, 119, 6);
    private static final Color DANGER_RED = new Color(220, 38, 38);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final BookingManager bookingManager;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final List<JButton> navButtons = new ArrayList<>();
    private String activeCard = CARD_DASHBOARD;

    // Dashboard components
    private JLabel kpiTotalRoomsVal;
    private JLabel kpiAvailableRoomsVal;
    private JLabel kpiActiveBookingsVal;
    private JLabel kpiRevenueVal;
    private DefaultTableModel dashboardRecentModel;

    // Rooms & Availability components
    private JComboBox<String> roomCategoryFilterCombo;
    private JSpinner roomCheckInSpinner;
    private JSpinner roomCheckOutSpinner;
    private JLabel roomAvailabilityHintLabel;
    private DefaultTableModel roomsTableModel;
    private JTable roomsTable;
    private boolean roomDateFilterActive = false;

    // Booking Form & Payment Simulation components
    private JSpinner bookingCheckInSpinner;
    private JSpinner bookingCheckOutSpinner;
    private JComboBox<String> bookingCategoryCombo;
    private JComboBox<RoomItem> bookingRoomCombo;
    private JTextField customerNameField;
    private JTextField customerPhoneField;
    private JSpinner guestsSpinner;
    private JLabel nightsSummaryLabel;
    private JLabel rateSummaryLabel;
    private JLabel totalAmountLabel;
    private JRadioButton cashRadio;
    private JRadioButton upiRadio;
    private JRadioButton cardRadio;
    private JLabel paymentDetailLabel;
    private JTextField paymentDetailField;
    private JLabel paymentSimStatusBadge;
    private JLabel bookingFeedbackLabel;

    // Reservation Details components
    private JTextField detailsSearchField;
    private JLabel detailBookingIdVal;
    private JLabel detailStatusBadge;
    private JLabel detailCustomerVal;
    private JLabel detailPhoneVal;
    private JLabel detailRoomVal;
    private JLabel detailAmenitiesVal;
    private JLabel detailDatesVal;
    private JLabel detailGuestsVal;
    private JLabel detailAmountVal;
    private JLabel detailPaymentIdVal;
    private JLabel detailPaymentMethodVal;
    private JLabel detailPaymentStatusBadge;
    private JLabel detailPaymentRefVal;
    private JButton detailPayButton;
    private JButton detailCancelButton;
    private Reservation currentDetailedReservation;

    // Payment Section components
    private JLabel paySuccessCountLabel;
    private JLabel payPendingCountLabel;
    private JLabel payFailedCountLabel;
    private JComboBox<String> paymentStatusFilterCombo;
    private DefaultTableModel paymentsTableModel;
    private JTable paymentsTable;
    private JComboBox<Payment.PaymentMethod> pendingPayMethodCombo;
    private JTextField pendingPayDetailField;

    // Booking History components
    private JTextField historySearchField;
    private JComboBox<String> historyStatusFilterCombo;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;

    public HotelReservationGUI(BookingManager bookingManager) {
        this.bookingManager = bookingManager;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);

        configureLookAndFeel();
        initializeWindow();
        buildLayout();
        refreshAllViews();
        showCard(CARD_DASHBOARD);
    }

    private void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }
    }

    private void initializeWindow() {
        setTitle("Hotel Reservation System - " + bookingManager.getHotel().getHotelName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1260, 790);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(APP_BG);
    }

    private void buildLayout() {
        getContentPane().add(createSidebar(), BorderLayout.WEST);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(APP_BG);
        rightWrapper.add(createTopBar(), BorderLayout.NORTH);

        contentPanel.setBackground(APP_BG);
        contentPanel.setBorder(new EmptyBorder(18, 22, 22, 22));
        contentPanel.add(createDashboardPanel(), CARD_DASHBOARD);
        contentPanel.add(createRoomsPanel(), CARD_ROOMS);
        contentPanel.add(createBookingPanel(), CARD_BOOKING);
        contentPanel.add(createReservationDetailsPanel(), CARD_DETAILS);
        contentPanel.add(createPaymentSectionPanel(), CARD_PAYMENTS);
        contentPanel.add(createHistoryPanel(), CARD_HISTORY);

        rightWrapper.add(contentPanel, BorderLayout.CENTER);
        getContentPane().add(rightWrapper, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(22, 14, 22, 14));

        JLabel brandTitle = new JLabel("GRAND HORIZON");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandSub = new JLabel("Hotel Reservation System");
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        brandSub.setForeground(new Color(148, 163, 184));
        brandSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandTitle);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(brandSub);
        sidebar.add(Box.createVerticalStrut(26));

        addNavButton(sidebar, "Welcome Dashboard", CARD_DASHBOARD);
        addNavButton(sidebar, "Rooms & Availability", CARD_ROOMS);
        addNavButton(sidebar, "New Booking Form", CARD_BOOKING);
        addNavButton(sidebar, "Reservation Details", CARD_DETAILS);
        addNavButton(sidebar, "Payment Center", CARD_PAYMENTS);
        addNavButton(sidebar, "Booking History", CARD_HISTORY);

        sidebar.add(Box.createVerticalGlue());

        JLabel storageNote = new JLabel("<html><span style='color:#94a3b8;font-size:10px;'>Data auto-saved to<br><b>data/*.csv</b> (File I/O)</span></html>");
        storageNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(storageNote);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setActionCommand(cardName);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(205, 42));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));

        btn.addActionListener(e -> showCard(cardName));
        navButtons.add(btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 22, 12, 22)
        ));

        JLabel title = new JLabel(bookingManager.getHotel().getHotelName() + "  |  " + bookingManager.getHotel().getAddress());
        title.setFont(FONT_BOLD);
        title.setForeground(TEXT_PRIMARY);

        JButton quickBookBtn = createStyledButton("+ New Reservation", PRIMARY_BLUE, Color.WHITE);
        quickBookBtn.addActionListener(e -> showCard(CARD_BOOKING));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(quickBookBtn, BorderLayout.EAST);
        return topBar;
    }

    private void showCard(String cardName) {
        this.activeCard = cardName;
        cardLayout.show(contentPanel, cardName);
        for (JButton btn : navButtons) {
            boolean isCurrent = btn.getActionCommand().equals(cardName);
            btn.setBackground(isCurrent ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        }
        if (CARD_BOOKING.equals(cardName)) {
            populateAvailableRoomsForBooking();
        }
    }

    // ==================== 1. WELCOME DASHBOARD ====================

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(APP_BG);

        // Hero Banner
        JPanel hero = new JPanel(new BorderLayout(16, 10));
        hero.setBackground(new Color(30, 58, 138));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        JLabel welcomeTitle = new JLabel("Welcome to " + bookingManager.getHotel().getHotelName());
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeTitle.setForeground(Color.WHITE);

        JLabel welcomeSub = new JLabel("Manage room availability, guest reservations, simulated payments, and persistent booking records.");
        welcomeSub.setFont(FONT_SUBTITLE);
        welcomeSub.setForeground(new Color(219, 234, 254));

        heroText.add(welcomeTitle);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(welcomeSub);

        JPanel heroActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        heroActions.setOpaque(false);
        JButton heroBookBtn = createStyledButton("Book a Room", SUCCESS_GREEN, Color.WHITE);
        heroBookBtn.addActionListener(e -> showCard(CARD_BOOKING));
        JButton heroRoomsBtn = createStyledButton("Check Availability", Color.WHITE, TEXT_PRIMARY);
        heroRoomsBtn.addActionListener(e -> showCard(CARD_ROOMS));
        JButton heroSearchBtn = createStyledButton("Find Booking ID", new Color(59, 130, 246), Color.WHITE);
        heroSearchBtn.addActionListener(e -> showCard(CARD_DETAILS));
        heroActions.add(heroBookBtn);
        heroActions.add(heroRoomsBtn);
        heroActions.add(heroSearchBtn);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(heroActions, BorderLayout.EAST);

        // KPI Grid
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        kpiTotalRoomsVal = new JLabel("0");
        kpiAvailableRoomsVal = new JLabel("0");
        kpiActiveBookingsVal = new JLabel("0");
        kpiRevenueVal = new JLabel("INR 0.00");

        kpiGrid.add(createKpiCard("Total Hotel Rooms", kpiTotalRoomsVal, PRIMARY_BLUE, "Standard, Deluxe & Suite"));
        kpiGrid.add(createKpiCard("Available Today", kpiAvailableRoomsVal, SUCCESS_GREEN, "Ready for immediate check-in"));
        kpiGrid.add(createKpiCard("Active Reservations", kpiActiveBookingsVal, WARNING_AMBER, "Confirmed & pending stays"));
        kpiGrid.add(createKpiCard("Confirmed Revenue", kpiRevenueVal, new Color(124, 58, 237), "Successful active payments"));

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(hero, BorderLayout.NORTH);
        topSection.add(kpiGrid, BorderLayout.CENTER);

        // Recent Bookings Card
        JPanel recentCard = createCardPanel("Recent Reservations Overview");
        String[] cols = {"Booking ID", "Customer", "Room", "Category", "Check-In", "Check-Out", "Total (INR)", "Payment", "Status"};
        dashboardRecentModel = createNonEditableTableModel(cols);
        JTable recentTable = createStyledTable(dashboardRecentModel);
        recentCard.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(recentCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accent, String subtitle) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BOLD);
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(TEXT_MUTED);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        return card;
    }

    // ==================== 2. ROOMS & AVAILABILITY ====================

    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(APP_BG);

        JPanel header = createPageHeader("Hotel Room Listing & Availability",
                "Browse Standard, Deluxe, and Suite rooms or check availability for specific stay dates.");

        // Filter bar
        JPanel filterCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterCard.setBackground(CARD_BG);
        filterCard.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        roomCategoryFilterCombo = new JComboBox<>(new String[]{"All", "Standard Room", "Deluxe Room", "Suite Room"});
        roomCheckInSpinner = createDateSpinner(LocalDate.now());
        roomCheckOutSpinner = createDateSpinner(LocalDate.now().plusDays(1));

        JButton checkDatesBtn = createStyledButton("Check Date Availability", PRIMARY_BLUE, Color.WHITE);
        checkDatesBtn.addActionListener(e -> {
            roomDateFilterActive = true;
            refreshRoomsTable();
        });

        JButton resetFilterBtn = createStyledButton("Show All Today", new Color(226, 232, 240), TEXT_PRIMARY);
        resetFilterBtn.addActionListener(e -> {
            roomDateFilterActive = false;
            roomCategoryFilterCombo.setSelectedIndex(0);
            refreshRoomsTable();
        });

        roomCategoryFilterCombo.addActionListener(e -> refreshRoomsTable());

        filterCard.add(new JLabel("Category:"));
        filterCard.add(roomCategoryFilterCombo);
        filterCard.add(new JLabel("Check-In:"));
        filterCard.add(roomCheckInSpinner);
        filterCard.add(new JLabel("Check-Out:"));
        filterCard.add(roomCheckOutSpinner);
        filterCard.add(checkDatesBtn);
        filterCard.add(resetFilterBtn);

        JPanel topWrap = new JPanel(new BorderLayout(0, 10));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(filterCard, BorderLayout.CENTER);

        // Rooms Table
        JPanel tableCard = createCardPanel("Rooms Directory");
        roomAvailabilityHintLabel = new JLabel("Showing current room inventory status.");
        roomAvailabilityHintLabel.setFont(FONT_SUBTITLE);
        roomAvailabilityHintLabel.setForeground(TEXT_MUTED);
        roomAvailabilityHintLabel.setBorder(new EmptyBorder(0, 0, 8, 0));

        String[] cols = {"Room No.", "Room Category", "Price / Night (INR)", "Max Guests", "Amenities", "Availability Status"};
        roomsTableModel = createNonEditableTableModel(cols);
        roomsTable = createStyledTable(roomsTableModel);
        roomsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        roomsTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        roomsTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        roomsTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        roomsTable.getColumnModel().getColumn(4).setPreferredWidth(360);
        roomsTable.getColumnModel().getColumn(5).setPreferredWidth(170);
        roomsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        JPanel tableContent = new JPanel(new BorderLayout());
        tableContent.setOpaque(false);
        tableContent.add(roomAvailabilityHintLabel, BorderLayout.NORTH);
        tableContent.add(new JScrollPane(roomsTable), BorderLayout.CENTER);
        tableCard.add(tableContent, BorderLayout.CENTER);

        // Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);
        JButton toggleMaintBtn = createStyledButton("Toggle Room Availability", WARNING_AMBER, Color.WHITE);
        toggleMaintBtn.addActionListener(e -> handleToggleSelectedRoomAvailability());
        JButton bookSelectedBtn = createStyledButton("Book Selected Room ->", SUCCESS_GREEN, Color.WHITE);
        bookSelectedBtn.addActionListener(e -> handleBookSelectedRoomFromTable());
        actionBar.add(toggleMaintBtn);
        actionBar.add(bookSelectedBtn);

        panel.add(topWrap, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(actionBar, BorderLayout.SOUTH);
        return panel;
    }

    private void handleToggleSelectedRoomAvailability() {
        int row = roomsTable.getSelectedRow();
        if (row < 0) {
            showWarning("Please select a room row first.");
            return;
        }
        int roomNumber = Integer.parseInt(roomsTableModel.getValueAt(row, 0).toString());
        try {
            bookingManager.toggleRoomAvailability(roomNumber);
            refreshAllViews();
            showInfo("Room " + roomNumber + " availability status updated and saved.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleBookSelectedRoomFromTable() {
        int row = roomsTable.getSelectedRow();
        if (row < 0) {
            showWarning("Please select a room from the table to book.");
            return;
        }
        int roomNumber = Integer.parseInt(roomsTableModel.getValueAt(row, 0).toString());
        String category = roomsTableModel.getValueAt(row, 1).toString();
        LocalDate checkIn = getSpinnerDate(roomCheckInSpinner);
        LocalDate checkOut = getSpinnerDate(roomCheckOutSpinner);

        try {
            bookingManager.validateDates(checkIn, checkOut);
            if (!bookingManager.isRoomAvailableForDates(roomNumber, checkIn, checkOut)) {
                showError("Room " + roomNumber + " is not available for " + checkIn + " to " + checkOut + ".");
                return;
            }
            setSpinnerDate(bookingCheckInSpinner, checkIn);
            setSpinnerDate(bookingCheckOutSpinner, checkOut);
            bookingCategoryCombo.setSelectedItem(category);
            populateAvailableRoomsForBooking();
            for (int i = 0; i < bookingRoomCombo.getItemCount(); i++) {
                RoomItem item = bookingRoomCombo.getItemAt(i);
                if (item.room.getRoomNumber() == roomNumber) {
                    bookingRoomCombo.setSelectedIndex(i);
                    break;
                }
            }
            recalculateBookingSummary();
            showCard(CARD_BOOKING);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== 3. NEW BOOKING FORM & PAYMENT SIMULATION ====================

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(APP_BG);

        panel.add(createPageHeader("New Room Reservation & Payment Simulation",
                "Search available rooms for your dates, enter guest details, calculate total amount, and simulate payment."),
                BorderLayout.NORTH);

        JPanel twoCols = new JPanel(new GridLayout(1, 2, 16, 0));
        twoCols.setOpaque(false);

        // Left Card: Guest & Room Selection
        JPanel formCard = createCardPanel("1. Guest & Stay Details");
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        bookingCheckInSpinner = createDateSpinner(LocalDate.now());
        bookingCheckOutSpinner = createDateSpinner(LocalDate.now().plusDays(1));
        bookingCategoryCombo = new JComboBox<>(new String[]{"All", "Standard Room", "Deluxe Room", "Suite Room"});
        bookingRoomCombo = new JComboBox<>();
        customerNameField = new JTextField(18);
        customerPhoneField = new JTextField(18);
        guestsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));

        JButton searchRoomsBtn = createStyledButton("Find Available Rooms", PRIMARY_BLUE, Color.WHITE);
        searchRoomsBtn.addActionListener(e -> populateAvailableRoomsForBooking());

        bookingCategoryCombo.addActionListener(e -> populateAvailableRoomsForBooking());
        bookingRoomCombo.addActionListener(e -> recalculateBookingSummary());
        bookingCheckInSpinner.addChangeListener(e -> recalculateBookingSummary());
        bookingCheckOutSpinner.addChangeListener(e -> recalculateBookingSummary());

        int y = 0;
        addFormRow(formGrid, gbc, y++, "Check-In Date:", bookingCheckInSpinner);
        addFormRow(formGrid, gbc, y++, "Check-Out Date:", bookingCheckOutSpinner);
        addFormRow(formGrid, gbc, y++, "Room Category:", bookingCategoryCombo);

        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0.35;
        formGrid.add(new JLabel(""), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        formGrid.add(searchRoomsBtn, gbc);
        y++;

        addFormRow(formGrid, gbc, y++, "Available Room:", bookingRoomCombo);
        addFormRow(formGrid, gbc, y++, "Customer Full Name:", customerNameField);
        addFormRow(formGrid, gbc, y++, "Phone Number:", customerPhoneField);
        addFormRow(formGrid, gbc, y++, "Number of Guests:", guestsSpinner);

        // Price Calculation Summary Box
        JPanel priceBox = new JPanel(new GridLayout(3, 2, 8, 6));
        priceBox.setBackground(new Color(248, 250, 252));
        priceBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(12, 14, 12, 14)
        ));

        nightsSummaryLabel = new JLabel("1 night(s)");
        nightsSummaryLabel.setFont(FONT_BOLD);
        rateSummaryLabel = new JLabel("INR 0.00 / night");
        rateSummaryLabel.setFont(FONT_BOLD);
        totalAmountLabel = new JLabel("INR 0.00");
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalAmountLabel.setForeground(PRIMARY_BLUE);

        priceBox.add(new JLabel("Stay Duration:"));
        priceBox.add(nightsSummaryLabel);
        priceBox.add(new JLabel("Room Rate:"));
        priceBox.add(rateSummaryLabel);
        priceBox.add(new JLabel("Total Booking Amount:"));
        priceBox.add(totalAmountLabel);

        JButton calcBtn = createStyledButton("Calculate Total Amount", new Color(226, 232, 240), TEXT_PRIMARY);
        calcBtn.addActionListener(e -> recalculateBookingSummary());

        JPanel leftBottom = new JPanel(new BorderLayout(0, 10));
        leftBottom.setOpaque(false);
        leftBottom.add(priceBox, BorderLayout.CENTER);
        leftBottom.add(calcBtn, BorderLayout.SOUTH);

        formCard.add(formGrid, BorderLayout.NORTH);
        formCard.add(leftBottom, BorderLayout.SOUTH);

        // Right Card: Payment Simulation
        JPanel paymentCard = createCardPanel("2. Simulated Payment & Confirmation");
        JPanel payBody = new JPanel();
        payBody.setOpaque(false);
        payBody.setLayout(new BoxLayout(payBody, BoxLayout.Y_AXIS));

        JLabel simNotice = new JLabel("<html><i>Note: This is a simulated payment module for demonstration only. No real money is processed.</i></html>");
        simNotice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        simNotice.setForeground(TEXT_MUTED);
        simNotice.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        methodPanel.setOpaque(false);
        methodPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        methodPanel.setBorder(BorderFactory.createTitledBorder("Select Payment Method"));

        cashRadio = new JRadioButton("Cash Payment", true);
        upiRadio = new JRadioButton("UPI Payment");
        cardRadio = new JRadioButton("Card Payment");
        cashRadio.setOpaque(false);
        upiRadio.setOpaque(false);
        cardRadio.setOpaque(false);

        ButtonGroup methodGroup = new ButtonGroup();
        methodGroup.add(cashRadio);
        methodGroup.add(upiRadio);
        methodGroup.add(cardRadio);

        methodPanel.add(cashRadio);
        methodPanel.add(upiRadio);
        methodPanel.add(cardRadio);

        JPanel payInputPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        payInputPanel.setOpaque(false);
        payInputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        payInputPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        paymentDetailLabel = new JLabel("Cash Receipt Note (Optional):");
        paymentDetailLabel.setFont(FONT_BOLD);
        paymentDetailField = new JTextField("Cash at front desk");

        payInputPanel.add(paymentDetailLabel);
        payInputPanel.add(paymentDetailField);

        cashRadio.addActionListener(e -> updatePaymentDetailPrompt());
        upiRadio.addActionListener(e -> updatePaymentDetailPrompt());
        cardRadio.addActionListener(e -> updatePaymentDetailPrompt());

        // Simulated Status Indicator
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel statusTitle = new JLabel("Last Payment Status:");
        statusTitle.setFont(FONT_BOLD);
        paymentSimStatusBadge = createBadgeLabel("Ready", new Color(226, 232, 240), TEXT_PRIMARY);
        statusRow.add(statusTitle);
        statusRow.add(paymentSimStatusBadge);

        bookingFeedbackLabel = new JLabel(" ");
        bookingFeedbackLabel.setFont(FONT_BOLD);
        bookingFeedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Action Buttons
        JPanel payBtnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        payBtnPanel.setOpaque(false);
        payBtnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        payBtnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JButton confirmPayBtn = createStyledButton("Pay & Confirm Booking", SUCCESS_GREEN, Color.WHITE);
        confirmPayBtn.addActionListener(e -> submitBooking(Payment.PaymentStatus.SUCCESSFUL));

        JButton pendingPayBtn = createStyledButton("Reserve (Payment Pending)", WARNING_AMBER, Color.WHITE);
        pendingPayBtn.addActionListener(e -> submitBooking(Payment.PaymentStatus.PENDING));

        JButton failPayBtn = createStyledButton("Simulate Payment Failure", DANGER_RED, Color.WHITE);
        failPayBtn.addActionListener(e -> submitBooking(Payment.PaymentStatus.FAILED));

        JButton clearFormBtn = createStyledButton("Clear Form", new Color(226, 232, 240), TEXT_PRIMARY);
        clearFormBtn.addActionListener(e -> clearBookingForm());

        payBtnPanel.add(confirmPayBtn);
        payBtnPanel.add(pendingPayBtn);
        payBtnPanel.add(failPayBtn);
        payBtnPanel.add(clearFormBtn);

        payBody.add(simNotice);
        payBody.add(Box.createVerticalStrut(12));
        payBody.add(methodPanel);
        payBody.add(Box.createVerticalStrut(12));
        payBody.add(payInputPanel);
        payBody.add(Box.createVerticalStrut(12));
        payBody.add(statusRow);
        payBody.add(Box.createVerticalStrut(10));
        payBody.add(bookingFeedbackLabel);
        payBody.add(Box.createVerticalGlue());
        payBody.add(payBtnPanel);

        paymentCard.add(payBody, BorderLayout.CENTER);

        twoCols.add(formCard);
        twoCols.add(paymentCard);
        panel.add(twoCols, BorderLayout.CENTER);
        return panel;
    }

    private void updatePaymentDetailPrompt() {
        if (cashRadio.isSelected()) {
            paymentDetailLabel.setText("Cash Receipt Note (Optional):");
            paymentDetailField.setText("Cash at front desk");
        } else if (upiRadio.isSelected()) {
            paymentDetailLabel.setText("Simulated UPI ID (e.g., guest@upi):");
            paymentDetailField.setText("guest@upi");
        } else {
            paymentDetailLabel.setText("Simulated Card Number / Last 4 Digits:");
            paymentDetailField.setText("4532-1100-8822-4242");
        }
    }

    private void populateAvailableRoomsForBooking() {
        LocalDate checkIn = getSpinnerDate(bookingCheckInSpinner);
        LocalDate checkOut = getSpinnerDate(bookingCheckOutSpinner);
        String category = (String) bookingCategoryCombo.getSelectedItem();

        RoomItem previouslySelected = (RoomItem) bookingRoomCombo.getSelectedItem();
        int previousRoomNo = previouslySelected != null ? previouslySelected.room.getRoomNumber() : -1;

        bookingRoomCombo.removeAllItems();
        try {
            List<Room> available = bookingManager.searchAvailableRooms(category, checkIn, checkOut);
            int selectIdx = 0;
            for (int i = 0; i < available.size(); i++) {
                Room r = available.get(i);
                bookingRoomCombo.addItem(new RoomItem(r));
                if (r.getRoomNumber() == previousRoomNo) {
                    selectIdx = i;
                }
            }
            if (!available.isEmpty()) {
                bookingRoomCombo.setSelectedIndex(selectIdx);
            }
        } catch (IllegalArgumentException ex) {
            // Dates invalid while editing; leave dropdown empty until valid
        }
        recalculateBookingSummary();
    }

    private void recalculateBookingSummary() {
        LocalDate checkIn = getSpinnerDate(bookingCheckInSpinner);
        LocalDate checkOut = getSpinnerDate(bookingCheckOutSpinner);
        RoomItem selected = (RoomItem) bookingRoomCombo.getSelectedItem();

        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            nightsSummaryLabel.setText("Invalid dates (Check-out must be after Check-in)");
            nightsSummaryLabel.setForeground(DANGER_RED);
            rateSummaryLabel.setText(selected != null ? String.format("INR %.2f / night", selected.room.getPricePerNight()) : "N/A");
            totalAmountLabel.setText("INR 0.00");
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        nightsSummaryLabel.setForeground(TEXT_PRIMARY);
        nightsSummaryLabel.setText(nights + " night(s)");

        if (selected == null) {
            rateSummaryLabel.setText("No available room selected");
            totalAmountLabel.setText("INR 0.00");
        } else {
            double total = bookingManager.calculateTotalAmount(selected.room, checkIn, checkOut);
            rateSummaryLabel.setText(String.format("INR %.2f / night (Max %d guests)",
                    selected.room.getPricePerNight(), selected.room.getMaxGuests()));
            totalAmountLabel.setText(String.format("INR %.2f", total));
        }
    }

    private void submitBooking(Payment.PaymentStatus desiredPaymentStatus) {
        LocalDate checkIn = getSpinnerDate(bookingCheckInSpinner);
        LocalDate checkOut = getSpinnerDate(bookingCheckOutSpinner);
        RoomItem selectedRoomItem = (RoomItem) bookingRoomCombo.getSelectedItem();

        if (selectedRoomItem == null) {
            showError("No available room is selected. Please click 'Find Available Rooms' for valid dates.");
            return;
        }

        String name = customerNameField.getText();
        String phone = customerPhoneField.getText();
        int guests = ((Number) guestsSpinner.getValue()).intValue();
        Payment.PaymentMethod method = getSelectedBookingPaymentMethod();
        String details = paymentDetailField.getText();

        try {
            Reservation created = bookingManager.createReservation(
                    name,
                    phone,
                    selectedRoomItem.room.getRoomNumber(),
                    checkIn,
                    checkOut,
                    guests,
                    method,
                    details,
                    desiredPaymentStatus
            );

            refreshAllViews();

            if (desiredPaymentStatus == Payment.PaymentStatus.FAILED) {
                setBadge(paymentSimStatusBadge, "Failed", new Color(254, 226, 226), DANGER_RED);
                bookingFeedbackLabel.setForeground(DANGER_RED);
                bookingFeedbackLabel.setText("Payment Failed! Room was NOT booked. Please retry payment.");
                showError("Simulated Payment Failed! The failed attempt has been recorded in Payment Center, and the room remains available.");
                return;
            }

            if (desiredPaymentStatus == Payment.PaymentStatus.PENDING) {
                setBadge(paymentSimStatusBadge, "Pending", new Color(254, 243, 199), WARNING_AMBER);
                bookingFeedbackLabel.setForeground(WARNING_AMBER);
                bookingFeedbackLabel.setText("Reserved with Pending Payment! Booking ID: " + created.getBookingId());
                showInfo("Reservation created with PENDING payment!\nBooking ID: " + created.getBookingId()
                        + "\nTotal: INR " + String.format("%.2f", created.getTotalAmount()));
            } else {
                setBadge(paymentSimStatusBadge, "Successful", new Color(209, 250, 229), new Color(4, 120, 87));
                bookingFeedbackLabel.setForeground(new Color(4, 120, 87));
                bookingFeedbackLabel.setText("Booking Confirmed! Booking ID: " + created.getBookingId());
                showInfo("Payment Successful & Reservation Confirmed!\nBooking ID: " + created.getBookingId()
                        + "\nRoom: " + created.getRoom().getRoomNumber() + " (" + created.getRoom().getRoomType() + ")"
                        + "\nTotal Paid: INR " + String.format("%.2f", created.getTotalAmount()));
            }

            clearBookingFormFieldsOnly();
            populateAvailableRoomsForBooking();
            loadReservationIntoDetails(created.getBookingId());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private Payment.PaymentMethod getSelectedBookingPaymentMethod() {
        if (upiRadio.isSelected()) {
            return Payment.PaymentMethod.UPI;
        }
        if (cardRadio.isSelected()) {
            return Payment.PaymentMethod.CARD;
        }
        return Payment.PaymentMethod.CASH;
    }

    private void clearBookingForm() {
        clearBookingFormFieldsOnly();
        setBadge(paymentSimStatusBadge, "Ready", new Color(226, 232, 240), TEXT_PRIMARY);
        bookingFeedbackLabel.setText(" ");
        populateAvailableRoomsForBooking();
    }

    private void clearBookingFormFieldsOnly() {
        customerNameField.setText("");
        customerPhoneField.setText("");
        guestsSpinner.setValue(1);
        cashRadio.setSelected(true);
        updatePaymentDetailPrompt();
    }

    // ==================== 4. RESERVATION DETAILS ====================

    private JPanel createReservationDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(APP_BG);

        panel.add(createPageHeader("Reservation Details & Management",
                "Search any booking by its unique Booking ID to inspect details, complete payment, or cancel."),
                BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(CARD_BG);
        searchBar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        detailsSearchField = new JTextField(20);
        JButton searchBtn = createStyledButton("Search Booking ID", PRIMARY_BLUE, Color.WHITE);
        searchBtn.addActionListener(e -> {
            String id = detailsSearchField.getText();
            Reservation found = bookingManager.findReservationById(id);
            if (found == null) {
                showWarning("No reservation found for Booking ID: " + id);
            } else {
                displayReservationDetails(found);
            }
        });

        searchBar.add(new JLabel("Enter Booking ID (e.g., BK-1001):"));
        searchBar.add(detailsSearchField);
        searchBar.add(searchBtn);

        JPanel detailCard = createCardPanel("Booking Summary");
        JPanel grid = new JPanel(new GridLayout(13, 2, 12, 10));
        grid.setOpaque(false);

        detailBookingIdVal = new JLabel("-");
        detailStatusBadge = createBadgeLabel("-", new Color(226, 232, 240), TEXT_PRIMARY);
        detailCustomerVal = new JLabel("-");
        detailPhoneVal = new JLabel("-");
        detailRoomVal = new JLabel("-");
        detailAmenitiesVal = new JLabel("-");
        detailDatesVal = new JLabel("-");
        detailGuestsVal = new JLabel("-");
        detailAmountVal = new JLabel("-");
        detailPaymentIdVal = new JLabel("-");
        detailPaymentMethodVal = new JLabel("-");
        detailPaymentStatusBadge = createBadgeLabel("-", new Color(226, 232, 240), TEXT_PRIMARY);
        detailPaymentRefVal = new JLabel("-");

        addDetailRow(grid, "Booking ID:", detailBookingIdVal);
        addDetailRow(grid, "Booking Status:", detailStatusBadge);
        addDetailRow(grid, "Customer Name:", detailCustomerVal);
        addDetailRow(grid, "Phone Number:", detailPhoneVal);
        addDetailRow(grid, "Room:", detailRoomVal);
        addDetailRow(grid, "Room Amenities:", detailAmenitiesVal);
        addDetailRow(grid, "Stay Dates:", detailDatesVal);
        addDetailRow(grid, "Number of Guests:", detailGuestsVal);
        addDetailRow(grid, "Total Amount:", detailAmountVal);
        addDetailRow(grid, "Payment ID:", detailPaymentIdVal);
        addDetailRow(grid, "Payment Method:", detailPaymentMethodVal);
        addDetailRow(grid, "Payment Status:", detailPaymentStatusBadge);
        addDetailRow(grid, "Payment Reference:", detailPaymentRefVal);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);
        detailPayButton = createStyledButton("Complete / Retry Payment", SUCCESS_GREEN, Color.WHITE);
        detailPayButton.setEnabled(false);
        detailPayButton.addActionListener(e -> openCompletePaymentDialog());

        detailCancelButton = createStyledButton("Cancel Reservation", DANGER_RED, Color.WHITE);
        detailCancelButton.setEnabled(false);
        detailCancelButton.addActionListener(e -> handleCancelDetailedReservation());

        actions.add(detailPayButton);
        actions.add(detailCancelButton);

        detailCard.add(grid, BorderLayout.CENTER);
        detailCard.add(actions, BorderLayout.SOUTH);

        JPanel centerWrap = new JPanel(new BorderLayout(0, 14));
        centerWrap.setOpaque(false);
        centerWrap.add(searchBar, BorderLayout.NORTH);
        centerWrap.add(detailCard, BorderLayout.CENTER);

        panel.add(centerWrap, BorderLayout.CENTER);
        return panel;
    }

    private void addDetailRow(JPanel grid, String labelText, JLabel valueComp) {
        JLabel key = new JLabel(labelText);
        key.setFont(FONT_BOLD);
        key.setForeground(TEXT_MUTED);
        valueComp.setFont(FONT_BODY);
        grid.add(key);
        grid.add(valueComp);
    }

    private void loadReservationIntoDetails(String bookingId) {
        detailsSearchField.setText(bookingId);
        Reservation res = bookingManager.findReservationById(bookingId);
        if (res != null) {
            displayReservationDetails(res);
        }
    }

    private void displayReservationDetails(Reservation res) {
        this.currentDetailedReservation = res;
        detailBookingIdVal.setText(res.getBookingId());

        if (res.getBookingStatus() == Reservation.BookingStatus.CONFIRMED) {
            setBadge(detailStatusBadge, "Confirmed", new Color(209, 250, 229), new Color(4, 120, 87));
        } else if (res.getBookingStatus() == Reservation.BookingStatus.PENDING_PAYMENT) {
            setBadge(detailStatusBadge, "Pending Payment", new Color(254, 243, 199), WARNING_AMBER);
        } else {
            setBadge(detailStatusBadge, "Cancelled", new Color(254, 226, 226), DANGER_RED);
        }

        detailCustomerVal.setText(res.getCustomer().getName() + " (" + res.getCustomer().getCustomerId() + ")");
        detailPhoneVal.setText(res.getCustomer().getPhoneNumber());
        detailRoomVal.setText("Room " + res.getRoom().getRoomNumber() + " - " + res.getRoom().getRoomType());
        detailAmenitiesVal.setText(res.getRoom().getAmenities());
        detailDatesVal.setText(res.getCheckInDate() + " to " + res.getCheckOutDate() + " (" + res.getNumberOfNights() + " night(s))");
        detailGuestsVal.setText(String.valueOf(res.getNumberOfGuests()));
        detailAmountVal.setText(String.format("INR %.2f", res.getTotalAmount()));

        Payment p = res.getPayment();
        if (p != null) {
            detailPaymentIdVal.setText(p.getPaymentId());
            detailPaymentMethodVal.setText(p.getPaymentMethod().getDisplayName());
            detailPaymentRefVal.setText(p.getReferenceDetails());
            applyPaymentStatusBadge(detailPaymentStatusBadge, p.getPaymentStatus());
        } else {
            detailPaymentIdVal.setText("N/A");
            detailPaymentMethodVal.setText("N/A");
            detailPaymentRefVal.setText("N/A");
            setBadge(detailPaymentStatusBadge, "Pending", new Color(254, 243, 199), WARNING_AMBER);
        }

        boolean isActive = res.isActive();
        boolean needsPayment = isActive && (p == null || p.getPaymentStatus() != Payment.PaymentStatus.SUCCESSFUL);
        detailPayButton.setEnabled(needsPayment);
        detailCancelButton.setEnabled(isActive);
    }

    private void handleCancelDetailedReservation() {
        if (currentDetailedReservation == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel booking " + currentDetailedReservation.getBookingId() + " and release Room "
                        + currentDetailedReservation.getRoom().getRoomNumber() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            bookingManager.cancelReservation(currentDetailedReservation.getBookingId());
            refreshAllViews();
            displayReservationDetails(currentDetailedReservation);
            showInfo("Reservation " + currentDetailedReservation.getBookingId() + " cancelled. Room availability released.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void openCompletePaymentDialog() {
        if (currentDetailedReservation == null) {
            return;
        }
        JDialog dialog = new JDialog(this, "Complete Simulated Payment - " + currentDetailedReservation.getBookingId(), true);
        dialog.setSize(420, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel body = new JPanel(new GridLayout(4, 2, 8, 10));
        body.setBorder(new EmptyBorder(16, 16, 8, 16));

        JComboBox<Payment.PaymentMethod> methodBox = new JComboBox<>(Payment.PaymentMethod.values());
        JTextField refField = new JTextField("Cash at front desk");
        methodBox.addActionListener(e -> {
            Payment.PaymentMethod m = (Payment.PaymentMethod) methodBox.getSelectedItem();
            if (m == Payment.PaymentMethod.UPI) {
                refField.setText("guest@upi");
            } else if (m == Payment.PaymentMethod.CARD) {
                refField.setText("4532-1100-8822-4242");
            } else {
                refField.setText("Cash at front desk");
            }
        });

        body.add(new JLabel("Amount Due:"));
        body.add(new JLabel(String.format("INR %.2f", currentDetailedReservation.getTotalAmount())));
        body.add(new JLabel("Payment Method:"));
        body.add(methodBox);
        body.add(new JLabel("Payment Reference:"));
        body.add(refField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        JButton paySuccessBtn = createStyledButton("Simulate Success", SUCCESS_GREEN, Color.WHITE);
        JButton payFailBtn = createStyledButton("Simulate Failure", DANGER_RED, Color.WHITE);

        paySuccessBtn.addActionListener(e -> {
            try {
                bookingManager.processPendingPayment(
                        currentDetailedReservation.getBookingId(),
                        (Payment.PaymentMethod) methodBox.getSelectedItem(),
                        refField.getText(),
                        false
                );
                refreshAllViews();
                displayReservationDetails(currentDetailedReservation);
                dialog.dispose();
                showInfo("Payment Successful! Booking is now Confirmed.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        payFailBtn.addActionListener(e -> {
            try {
                bookingManager.processPendingPayment(
                        currentDetailedReservation.getBookingId(),
                        (Payment.PaymentMethod) methodBox.getSelectedItem(),
                        refField.getText(),
                        true
                );
                refreshAllViews();
                displayReservationDetails(currentDetailedReservation);
                dialog.dispose();
                showError("Simulated Payment Failed! Status updated to Failed.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        btns.add(payFailBtn);
        btns.add(paySuccessBtn);
        dialog.add(body, BorderLayout.CENTER);
        dialog.add(btns, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==================== 5. PAYMENT SECTION ====================

    private JPanel createPaymentSectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(APP_BG);

        panel.add(createPageHeader("Payment Simulation & Transaction Center",
                "Track Cash, UPI, and Card payment simulations across Successful, Pending, and Failed states."),
                BorderLayout.NORTH);

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 14, 0));
        summaryRow.setOpaque(false);
        paySuccessCountLabel = new JLabel("0");
        payPendingCountLabel = new JLabel("0");
        payFailedCountLabel = new JLabel("0");

        summaryRow.add(createKpiCard("Successful Payments", paySuccessCountLabel, SUCCESS_GREEN, "Completed transactions"));
        summaryRow.add(createKpiCard("Pending Payments", payPendingCountLabel, WARNING_AMBER, "Awaiting settlement"));
        summaryRow.add(createKpiCard("Failed Attempts", payFailedCountLabel, DANGER_RED, "Simulated declines"));

        JPanel tableCard = createCardPanel("Payment Transactions Log");
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setOpaque(false);
        paymentStatusFilterCombo = new JComboBox<>(new String[]{"All", "Successful", "Pending", "Failed"});
        paymentStatusFilterCombo.addActionListener(e -> refreshPaymentsTable());
        filterBar.add(new JLabel("Filter Status:"));
        filterBar.add(paymentStatusFilterCombo);

        String[] cols = {"Payment ID", "Booking ID", "Method", "Amount (INR)", "Status", "Details", "Date & Time"};
        paymentsTableModel = createNonEditableTableModel(cols);
        paymentsTable = createStyledTable(paymentsTableModel);
        paymentsTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        JPanel centerBody = new JPanel(new BorderLayout(0, 8));
        centerBody.setOpaque(false);
        centerBody.add(filterBar, BorderLayout.NORTH);
        centerBody.add(new JScrollPane(paymentsTable), BorderLayout.CENTER);
        tableCard.add(centerBody, BorderLayout.CENTER);

        // Settle Pending Payment Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionBar.setBackground(CARD_BG);
        actionBar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        pendingPayMethodCombo = new JComboBox<>(Payment.PaymentMethod.values());
        pendingPayDetailField = new JTextField("Cash at front desk", 16);
        pendingPayMethodCombo.addActionListener(e -> {
            Payment.PaymentMethod m = (Payment.PaymentMethod) pendingPayMethodCombo.getSelectedItem();
            if (m == Payment.PaymentMethod.UPI) {
                pendingPayDetailField.setText("guest@upi");
            } else if (m == Payment.PaymentMethod.CARD) {
                pendingPayDetailField.setText("4532-1100-8822-4242");
            } else {
                pendingPayDetailField.setText("Cash at front desk");
            }
        });

        JButton settleBtn = createStyledButton("Process Selected Pending Payment", SUCCESS_GREEN, Color.WHITE);
        settleBtn.addActionListener(e -> handleSettleSelectedPayment(false));
        JButton failBtn = createStyledButton("Simulate Failure", DANGER_RED, Color.WHITE);
        failBtn.addActionListener(e -> handleSettleSelectedPayment(true));

        actionBar.add(new JLabel("Method:"));
        actionBar.add(pendingPayMethodCombo);
        actionBar.add(new JLabel("Details:"));
        actionBar.add(pendingPayDetailField);
        actionBar.add(settleBtn);
        actionBar.add(failBtn);

        JPanel mainWrap = new JPanel(new BorderLayout(0, 14));
        mainWrap.setOpaque(false);
        mainWrap.add(summaryRow, BorderLayout.NORTH);
        mainWrap.add(tableCard, BorderLayout.CENTER);
        mainWrap.add(actionBar, BorderLayout.SOUTH);

        panel.add(mainWrap, BorderLayout.CENTER);
        return panel;
    }

    private void handleSettleSelectedPayment(boolean simulateFailure) {
        int row = paymentsTable.getSelectedRow();
        if (row < 0) {
            showWarning("Please select a payment row from the table first.");
            return;
        }
        String bookingId = paymentsTableModel.getValueAt(row, 1).toString();
        String status = paymentsTableModel.getValueAt(row, 4).toString();
        if ("Successful".equalsIgnoreCase(status)) {
            showInfo("This payment is already Successful.");
            return;
        }
        try {
            bookingManager.processPendingPayment(
                    bookingId,
                    (Payment.PaymentMethod) pendingPayMethodCombo.getSelectedItem(),
                    pendingPayDetailField.getText(),
                    simulateFailure
            );
            refreshAllViews();
            if (simulateFailure) {
                showError("Simulated Payment Failure recorded for Booking " + bookingId + ".");
            } else {
                showInfo("Payment Successful! Booking " + bookingId + " is now Confirmed.");
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== 6. BOOKING HISTORY ====================

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(APP_BG);

        panel.add(createPageHeader("Booking History & All Reservations",
                "Search reservations by Booking ID, customer name, phone, or room number."),
                BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBar.setBackground(CARD_BG);
        searchBar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        historySearchField = new JTextField(20);
        historyStatusFilterCombo = new JComboBox<>(new String[]{"All", "Confirmed", "Pending Payment", "Cancelled"});
        JButton searchBtn = createStyledButton("Search", PRIMARY_BLUE, Color.WHITE);
        JButton refreshBtn = createStyledButton("Reset", new Color(226, 232, 240), TEXT_PRIMARY);

        searchBtn.addActionListener(e -> refreshHistoryTable());
        historyStatusFilterCombo.addActionListener(e -> refreshHistoryTable());
        refreshBtn.addActionListener(e -> {
            historySearchField.setText("");
            historyStatusFilterCombo.setSelectedIndex(0);
            refreshHistoryTable();
        });

        searchBar.add(new JLabel("Search:"));
        searchBar.add(historySearchField);
        searchBar.add(new JLabel("Status:"));
        searchBar.add(historyStatusFilterCombo);
        searchBar.add(searchBtn);
        searchBar.add(refreshBtn);

        JPanel tableCard = createCardPanel("All Reservations");
        String[] cols = {"Booking ID", "Customer", "Phone", "Room", "Category", "Check-In", "Check-Out", "Guests", "Total (INR)", "Payment", "Status"};
        historyTableModel = createNonEditableTableModel(cols);
        historyTable = createStyledTable(historyTableModel);
        historyTable.getColumnModel().getColumn(9).setCellRenderer(new StatusCellRenderer());
        historyTable.getColumnModel().getColumn(10).setCellRenderer(new StatusCellRenderer());
        tableCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);
        JButton viewDetailsBtn = createStyledButton("View Details", PRIMARY_BLUE, Color.WHITE);
        viewDetailsBtn.addActionListener(e -> {
            int row = historyTable.getSelectedRow();
            if (row < 0) {
                showWarning("Please select a reservation from the table.");
                return;
            }
            String bookingId = historyTableModel.getValueAt(row, 0).toString();
            loadReservationIntoDetails(bookingId);
            showCard(CARD_DETAILS);
        });

        JButton cancelBookingBtn = createStyledButton("Cancel Selected Reservation", DANGER_RED, Color.WHITE);
        cancelBookingBtn.addActionListener(e -> {
            int row = historyTable.getSelectedRow();
            if (row < 0) {
                showWarning("Please select a reservation to cancel.");
                return;
            }
            String bookingId = historyTableModel.getValueAt(row, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to cancel reservation " + bookingId + "?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    bookingManager.cancelReservation(bookingId);
                    refreshAllViews();
                    showInfo("Reservation " + bookingId + " cancelled and room availability updated.");
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });

        actionBar.add(viewDetailsBtn);
        actionBar.add(cancelBookingBtn);

        JPanel centerWrap = new JPanel(new BorderLayout(0, 14));
        centerWrap.setOpaque(false);
        centerWrap.add(searchBar, BorderLayout.NORTH);
        centerWrap.add(tableCard, BorderLayout.CENTER);

        panel.add(centerWrap, BorderLayout.CENTER);
        panel.add(actionBar, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== REFRESH DATA METHODS ====================

    public void refreshAllViews() {
        refreshDashboard();
        refreshRoomsTable();
        refreshPaymentsTable();
        refreshHistoryTable();
        if (CARD_BOOKING.equals(activeCard)) {
            populateAvailableRoomsForBooking();
        }
    }

    private void refreshDashboard() {
        kpiTotalRoomsVal.setText(String.valueOf(bookingManager.getTotalRoomsCount()));
        kpiAvailableRoomsVal.setText(String.valueOf(bookingManager.getAvailableRoomsTodayCount()));
        kpiActiveBookingsVal.setText(String.valueOf(bookingManager.getActiveReservationsCount()));
        kpiRevenueVal.setText(String.format("INR %.2f", bookingManager.getTotalConfirmedRevenue()));

        dashboardRecentModel.setRowCount(0);
        List<Reservation> all = bookingManager.getAllReservations();
        int limit = Math.min(all.size(), 10);
        for (int i = 0; i < limit; i++) {
            Reservation r = all.get(i);
            String payStatus = r.getPayment() != null ? r.getPayment().getPaymentStatus().getDisplayName() : "Pending";
            dashboardRecentModel.addRow(new Object[]{
                    r.getBookingId(),
                    r.getCustomer().getName(),
                    r.getRoom().getRoomNumber(),
                    r.getRoom().getRoomType(),
                    r.getCheckInDate(),
                    r.getCheckOutDate(),
                    String.format("%.2f", r.getTotalAmount()),
                    payStatus,
                    r.getBookingStatus().getDisplayName()
            });
        }
    }

    private void refreshRoomsTable() {
        roomsTableModel.setRowCount(0);
        String selectedCategory = (String) roomCategoryFilterCombo.getSelectedItem();

        LocalDate checkIn = getSpinnerDate(roomCheckInSpinner);
        LocalDate checkOut = getSpinnerDate(roomCheckOutSpinner);

        if (roomDateFilterActive) {
            try {
                bookingManager.validateDates(checkIn, checkOut);
                roomAvailabilityHintLabel.setText("Showing availability for dates: " + checkIn + " to " + checkOut);
                roomAvailabilityHintLabel.setForeground(PRIMARY_BLUE);
            } catch (IllegalArgumentException ex) {
                roomAvailabilityHintLabel.setText("Date check warning: " + ex.getMessage());
                roomAvailabilityHintLabel.setForeground(DANGER_RED);
                roomDateFilterActive = false;
            }
        } else {
            roomAvailabilityHintLabel.setText("Showing current room inventory status (today: " + LocalDate.now() + ").");
            roomAvailabilityHintLabel.setForeground(TEXT_MUTED);
        }

        List<Room> rooms = bookingManager.getHotel().getRoomsByCategory(selectedCategory);
        for (Room room : rooms) {
            String status;
            if (roomDateFilterActive) {
                boolean free = bookingManager.isRoomAvailableForDates(room.getRoomNumber(), checkIn, checkOut);
                status = free ? "Available" : "Booked / Unavailable";
            } else {
                status = bookingManager.getRoomDisplayStatus(room);
            }
            roomsTableModel.addRow(new Object[]{
                    room.getRoomNumber(),
                    room.getRoomType(),
                    String.format("%.2f", room.getPricePerNight()),
                    room.getMaxGuests(),
                    room.getAmenities(),
                    status
            });
        }
    }

    private void refreshPaymentsTable() {
        paymentsTableModel.setRowCount(0);
        String filter = (String) paymentStatusFilterCombo.getSelectedItem();
        int successCount = 0;
        int pendingCount = 0;
        int failedCount = 0;

        for (Payment p : bookingManager.getAllPayments()) {
            if (p.getPaymentStatus() == Payment.PaymentStatus.SUCCESSFUL) {
                successCount++;
            } else if (p.getPaymentStatus() == Payment.PaymentStatus.PENDING) {
                pendingCount++;
            } else {
                failedCount++;
            }

            if (filter == null || "All".equals(filter)
                    || p.getPaymentStatus().getDisplayName().equalsIgnoreCase(filter)) {
                paymentsTableModel.addRow(new Object[]{
                        p.getPaymentId(),
                        p.getBookingId(),
                        p.getPaymentMethod().getDisplayName(),
                        String.format("%.2f", p.getAmount()),
                        p.getPaymentStatus().getDisplayName(),
                        p.getReferenceDetails(),
                        p.getFormattedPaymentDate()
                });
            }
        }

        paySuccessCountLabel.setText(String.valueOf(successCount));
        payPendingCountLabel.setText(String.valueOf(pendingCount));
        payFailedCountLabel.setText(String.valueOf(failedCount));
    }

    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        String query = historySearchField.getText();
        String statusFilter = (String) historyStatusFilterCombo.getSelectedItem();

        List<Reservation> matches = bookingManager.searchReservations(query);
        for (Reservation r : matches) {
            if (statusFilter != null && !"All".equals(statusFilter)
                    && !r.getBookingStatus().getDisplayName().equalsIgnoreCase(statusFilter)) {
                continue;
            }
            String payStatus = r.getPayment() != null ? r.getPayment().getPaymentStatus().getDisplayName() : "Pending";
            historyTableModel.addRow(new Object[]{
                    r.getBookingId(),
                    r.getCustomer().getName(),
                    r.getCustomer().getPhoneNumber(),
                    r.getRoom().getRoomNumber(),
                    r.getRoom().getRoomType(),
                    r.getCheckInDate(),
                    r.getCheckOutDate(),
                    r.getNumberOfGuests(),
                    String.format("%.2f", r.getTotalAmount()),
                    payStatus,
                    r.getBookingStatus().getDisplayName()
            });
        }
    }

    // ==================== UI UTILITY HELPERS ====================

    private JPanel createPageHeader(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(TEXT_PRIMARY);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SUBTITLE);
        subLbl.setForeground(TEXT_MUTED);

        header.add(titleLbl);
        header.add(Box.createVerticalStrut(3));
        header.add(subLbl);
        return header;
    }

    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SECTION);
        titleLbl.setForeground(TEXT_PRIMARY);
        titleLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 0, 8, 0)
        ));

        card.add(titleLbl, BorderLayout.NORTH);
        return card;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 15, 8, 15));
        return btn;
    }

    private DefaultTableModel createNonEditableTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 34));
        return table;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private JSpinner createDateSpinner(LocalDate initialDate) {
        Date init = Date.from(initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(init, null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        spinner.setPreferredSize(new Dimension(130, 28));
        return spinner;
    }

    private LocalDate getSpinnerDate(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException ignored) {
            // Keep last valid value
        }
        Date date = (Date) spinner.getValue();
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void setSpinnerDate(JSpinner spinner, LocalDate date) {
        Date d = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setValue(d);
    }

    private JLabel createBadgeLabel(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setFont(FONT_BOLD);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setBorder(new EmptyBorder(4, 10, 4, 10));
        return label;
    }

    private void setBadge(JLabel badge, String text, Color bg, Color fg) {
        badge.setText(text);
        badge.setBackground(bg);
        badge.setForeground(fg);
    }

    private void applyPaymentStatusBadge(JLabel badge, Payment.PaymentStatus status) {
        if (status == Payment.PaymentStatus.SUCCESSFUL) {
            setBadge(badge, "Successful", new Color(209, 250, 229), new Color(4, 120, 87));
        } else if (status == Payment.PaymentStatus.PENDING) {
            setBadge(badge, "Pending", new Color(254, 243, 199), WARNING_AMBER);
        } else {
            setBadge(badge, "Failed", new Color(254, 226, 226), DANGER_RED);
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation / Action Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class RoomItem {
        private final Room room;

        RoomItem(Room room) {
            this.room = room;
        }

        @Override
        public String toString() {
            return String.format("Room %d - %s (INR %.2f/night, Max %d)",
                    room.getRoomNumber(), room.getRoomType(), room.getPricePerNight(), room.getMaxGuests());
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            setFont(FONT_BOLD);
            if (!isSelected) {
                if (text.equalsIgnoreCase("Available") || text.equalsIgnoreCase("Confirmed")
                        || text.equalsIgnoreCase("Successful")) {
                    comp.setForeground(new Color(4, 120, 87));
                } else if (text.startsWith("Reserved") || text.toLowerCase().contains("pending")) {
                    comp.setForeground(WARNING_AMBER);
                } else if (text.contains("Booked") || text.contains("Unavailable")
                        || text.equalsIgnoreCase("Cancelled") || text.equalsIgnoreCase("Failed")) {
                    comp.setForeground(DANGER_RED);
                } else {
                    comp.setForeground(TEXT_PRIMARY);
                }
            }
            return comp;
        }
    }
}
