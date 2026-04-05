package com.library.dto.request.Report;
import com.library.dto.request.ReportImage.ReportImageDetail;
import com.library.dto.request.Seat.SeatProfile;
import com.library.dto.request.User.UserShow;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportProfile {
    private int id;
    private UserShow reporter;
    private int roomId;
    private String description;
    private SeatProfile seat;
    private List<ReportImageDetail> reportImages;
    private LocalDateTime createTime;
    private String status;
    private String reportedId;
    private String reportedNickname;
}
