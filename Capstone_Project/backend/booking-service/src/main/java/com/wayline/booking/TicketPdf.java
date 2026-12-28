package com.wayline.booking;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.time.format.DateTimeFormatter;

final class TicketPdf {
    private TicketPdf(){}
    private static String escape(String value){
        return value.replaceAll("[^\\x20-\\x7E]","?").replace("\\","\\\\").replace("(","\\(").replace(")","\\)");
    }
    static byte[] render(BookingService.Ticket ticket){
        DateTimeFormatter fmt=DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
        List<String> lines=List.of("BOOKING REFERENCE: "+ticket.reference(),
          "Passenger: "+ticket.passengerName(),
          "Route: "+ticket.origin()+" to "+ticket.destination(),
          "Operator: "+ticket.operatorName()+" | "+ticket.busRegistration(),
          "Departure (IST): "+ticket.departure().format(fmt),
          "Arrival (IST): "+ticket.arrival().format(fmt),
          "Boarding: "+ticket.boardingPoint(),"Drop-off: "+ticket.droppingPoint(),
          "Seats: "+ticket.seats(),
          "Total: INR "+ticket.total(),"Payment: "+ticket.transactionReference(),
          "Status: CONFIRMED","This academic booking uses a test-mode payment.",
          "Please arrive 20 minutes before departure.");
        StringBuilder stream=new StringBuilder("0.05 0.22 0.19 rg\nBT /F1 28 Tf 45 785 Td (WAYLINE) Tj ET\nBT /F1 14 Tf 45 753 Td (Electronic bus ticket) Tj ET\n");
        int y=705;
        for(String line:lines){stream.append("BT /F1 12 Tf 45 ").append(y).append(" Td (").append(escape(line)).append(") Tj ET\n");y-=29;}
        byte[] contents=stream.toString().getBytes(StandardCharsets.US_ASCII);
        List<String> objects=List.of("<< /Type /Catalog /Pages 2 0 R >>","<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
            "<< /Length "+contents.length+" >>\nstream\n"+stream+"endstream");
        ByteArrayOutputStream output=new ByteArrayOutputStream();
        output.writeBytes("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));
        List<Integer> offsets=new ArrayList<>();offsets.add(0);
        for(int i=0;i<objects.size();i++){
            offsets.add(output.size());output.writeBytes(((i+1)+" 0 obj\n"+objects.get(i)+"\nendobj\n").getBytes(StandardCharsets.US_ASCII));
        }
        int xref=output.size();StringBuilder tail=new StringBuilder("xref\n0 "+offsets.size()+"\n0000000000 65535 f \n");
        for(int i=1;i<offsets.size();i++)tail.append(String.format(java.util.Locale.ROOT,"%010d 00000 n \n",offsets.get(i)));
        tail.append("trailer\n<< /Size ").append(offsets.size()).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF\n");
        output.writeBytes(tail.toString().getBytes(StandardCharsets.US_ASCII));return output.toByteArray();
    }
}
