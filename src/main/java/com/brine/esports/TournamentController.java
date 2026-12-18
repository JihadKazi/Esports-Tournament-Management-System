package com.brine.esports;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class TournamentController {

    // Simple in-memory lists: no database is used in this beginner project.
    private final List<Team> teams = new ArrayList<>();
    private final List<Match> matches = new ArrayList<>();
    private String tournamentName = "DIU E-Sports Championship";
    private String gameTitle = "Valorant";
    private String format = "Single Elimination";
    private String deadline = "2026-12-30";
    private int maxTeams = 16;
    private int nextTeamId = 1;
    private int nextMatchId = 1;
    private String message = "Welcome! Register a team to get started.";

    @GetMapping("/")
    public String home(Model model) {
        List<Standing> standings = makeStandings();
        model.addAttribute("teams", teams);
        model.addAttribute("matches", matches);
        model.addAttribute("standings", standings);
        model.addAttribute("tournamentName", tournamentName);
        model.addAttribute("gameTitle", gameTitle);
        model.addAttribute("format", format);
        model.addAttribute("deadline", deadline);
        model.addAttribute("maxTeams", maxTeams);
        model.addAttribute("message", message);
        return "index";
    }

    @PostMapping("/tournament")
    public String createTournament(@RequestParam String tournamentName,
                                   @RequestParam String gameTitle,
                                   @RequestParam String format,
                                   @RequestParam String deadline,
                                   @RequestParam int maxTeams) {
        if (tournamentName.isBlank() || gameTitle.isBlank() || maxTeams < 2) {
            message = "Please enter valid tournament details. Maximum teams must be at least 2.";
        } else {
            this.tournamentName = tournamentName;
            this.gameTitle = gameTitle;
            this.format = format;
            this.deadline = deadline;
            this.maxTeams = maxTeams;
            message = "Tournament details updated.";
        }
        return "redirect:/";
    }

    @PostMapping("/teams/register")
    public String registerTeam(@RequestParam String teamName,
                               @RequestParam String captain,
                               @RequestParam String players) {
        if (teamName.isBlank() || captain.isBlank() || players.isBlank()) {
            message = "All registration fields are required.";
            return "redirect:/";
        }
        if (teams.size() >= maxTeams) {
            message = "Registration limit reached.";
            return "redirect:/";
        }
        for (Team team : teams) {
            if (team.teamName.equalsIgnoreCase(teamName.trim())) {
                message = "This team name is already registered.";
                return "redirect:/";
            }
        }
        teams.add(new Team(nextTeamId++, teamName.trim(), captain.trim(), players.trim(), "Pending"));
        message = "Team registered successfully. Status: Pending.";
        return "redirect:/";
    }

    @PostMapping("/teams/{id}/status")
    public String changeStatus(@PathVariable int id, @RequestParam String status) {
        for (Team team : teams) {
            if (team.id == id) {
                if (status.equals("Approved") && approvedCount() >= maxTeams) {
                    message = "Maximum approved team limit reached.";
                } else if (status.equals("Approved") || status.equals("Rejected")) {
                    team.status = status;
                    message = team.teamName + " is now " + status + ".";
                }
                break;
            }
        }
        return "redirect:/";
    }

    @PostMapping("/teams/{id}/delete")
    public String deleteTeam(@PathVariable int id) {
        teams.removeIf(team -> team.id == id);
        matches.removeIf(match -> match.teamA.id == id || match.teamB.id == id);
        message = "Team deleted.";
        return "redirect:/";
    }

    @PostMapping("/schedule")
    public String generateSchedule() {
        List<Team> approved = new ArrayList<>();
        for (Team team : teams) {
            if (team.status.equals("Approved")) approved.add(team);
        }
        if (approved.size() < 2) {
            message = "At least two approved teams are needed to generate a schedule.";
            return "redirect:/";
        }
        matches.clear();
        for (int i = 0; i + 1 < approved.size(); i += 2) {
            matches.add(new Match(nextMatchId++, approved.get(i), approved.get(i + 1)));
        }
        message = "Match schedule generated.";
        return "redirect:/";
    }

    @PostMapping("/matches/{id}/score")
    public String enterScore(@PathVariable int id, @RequestParam int scoreA, @RequestParam int scoreB) {
        for (Match match : matches) {
            if (match.id == id) {
                if (scoreA < 0 || scoreB < 0 || scoreA == scoreB) {
                    message = "Scores must be non-negative and cannot be tied.";
                } else {
                    match.scoreA = scoreA;
                    match.scoreB = scoreB;
                    match.completed = true;
                    message = "Match result saved. Winner: " + match.winner();
                }
                break;
            }
        }
        return "redirect:/";
    }

    private int approvedCount() {
        int count = 0;
        for (Team team : teams) if (team.status.equals("Approved")) count++;
        return count;
    }

    private List<Standing> makeStandings() {
        List<Standing> result = new ArrayList<>();
        for (Team team : teams) {
            if (team.status.equals("Approved")) result.add(new Standing(team.teamName));
        }
        for (Match match : matches) {
            if (match.completed) {
                Standing a = findStanding(result, match.teamA.teamName);
                Standing b = findStanding(result, match.teamB.teamName);
                if (match.scoreA > match.scoreB) {
                    a.wins++; a.points += 3; b.losses++;
                } else {
                    b.wins++; b.points += 3; a.losses++;
                }
                a.played++; b.played++;
            }
        }
        result.sort(Comparator.comparingInt((Standing s) -> s.points).reversed());
        return result;
    }

    private Standing findStanding(List<Standing> list, String name) {
        for (Standing standing : list) if (standing.teamName.equals(name)) return standing;
        return new Standing(name);
    }

    public static class Team {
        public int id;
        public String teamName;
        public String captain;
        public String players;
        public String status;

        public Team(int id, String teamName, String captain, String players, String status) {
            this.id = id;
            this.teamName = teamName;
            this.captain = captain;
            this.players = players;
            this.status = status;
        }
    }

    public static class Match {
        public int id;
        public Team teamA;
        public Team teamB;
        public Integer scoreA;
        public Integer scoreB;
        public boolean completed;

        public Match(int id, Team teamA, Team teamB) {
            this.id = id;
            this.teamA = teamA;
            this.teamB = teamB;
        }

        public String winner() {
            if (!completed) return "Not decided";
            return scoreA > scoreB ? teamA.teamName : teamB.teamName;
        }
    }

    public static class Standing {
        public String teamName;
        public int played;
        public int wins;
        public int losses;
        public int points;

        public Standing(String teamName) { this.teamName = teamName; }
    }
}
