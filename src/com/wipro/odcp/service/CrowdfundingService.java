package com.wipro.odcp.service;

import java.util.ArrayList;
import java.util.HashSet;

import com.wipro.odcp.entity.Campaign;
import com.wipro.odcp.entity.Contribution;
import com.wipro.odcp.entity.User;
import com.wipro.odcp.util.CampaignNotFoundException;
import com.wipro.odcp.util.InvalidContributionException;
import com.wipro.odcp.util.UserNotFoundException;

public class CrowdfundingService {

    private ArrayList<User> users;
    private ArrayList<Campaign> campaigns;
    private ArrayList<Contribution> contributions;

   
    public CrowdfundingService(ArrayList<User> users,
                               ArrayList<Campaign> campaigns,
                               ArrayList<Contribution> contributions) {
        this.users = users;
        this.campaigns = campaigns;
        this.contributions = contributions;
    }


    public void addUser(User u) {

        for (User user : users) {
            if (user.getUserId().equals(u.getUserId())) {
                System.out.println("User ID already exists.");
                return;
            }
        }

        users.add(u);
        System.out.println("User added successfully.");
    }


    public User findUser(String userId)
            throws UserNotFoundException {

        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }

        throw new UserNotFoundException(
                "User with ID " + userId + " not found.");
    }


    public void createCampaign(Campaign c)
            throws UserNotFoundException {

     
        findUser(c.getOwnerId());

     
        if (c.getTitle() == null ||
            c.getTitle().trim().isEmpty()) {

            System.out.println("Invalid campaign title.");
            return;
        }

     
        if (c.getDescription() == null ||
            c.getDescription().trim().isEmpty()) {

            System.out.println("Invalid campaign description.");
            return;
        }

        
        c.setCollectedAmount(0);
        c.setActive(true);

        campaigns.add(c);

        System.out.println("Campaign created successfully.");
    }

   
    public Campaign findCampaign(String campaignId)
            throws CampaignNotFoundException {

        for (Campaign campaign : campaigns) {

            if (campaign.getCampaignId()
                        .equals(campaignId)) {

                return campaign;
            }
        }

        throw new CampaignNotFoundException(
                "Campaign with ID "
                        + campaignId + " not found.");
    }

   
    public void contribute(String contributionId,
                           String userId,
                           String campaignId,
                           double amount,
                           String date)
            throws UserNotFoundException,
                   CampaignNotFoundException,
                   InvalidContributionException {

    
        findUser(userId);

    
        Campaign campaign = findCampaign(campaignId);

       
        if (!campaign.getActive()) {

            throw new InvalidContributionException(
                    "Campaign is no longer active.");
        }

   
        if (amount <= 0) {

            throw new InvalidContributionException(
                    "Contribution amount must be positive.");
        }

        for (Contribution c : contributions) {

            if (c.getContributionId()
                    .equals(contributionId)) {

                throw new InvalidContributionException(
                        "Duplicate contribution ID.");
            }
        }

        Contribution contribution =
                new Contribution(contributionId,
                                 userId,
                                 campaignId,
                                 amount,
                                 date);

        
        contributions.add(contribution);

      
        campaign.setCollectedAmount(
                campaign.getCollectedAmount()
                        + amount);

        System.out.println("Contribution successful.");
    }

   
    public ArrayList<Contribution>
            getContributionsForCampaign(
                    String campaignId) {

        ArrayList<Contribution> result =
                new ArrayList<Contribution>();

        for (Contribution c : contributions) {

            if (c.getCampaignId()
                    .equals(campaignId)) {

                result.add(c);
            }
        }

        return result;
    }


    public ArrayList<Contribution>
            getContributionsByUser(
                    String userId) {

        ArrayList<Contribution> result =
                new ArrayList<Contribution>();

        for (Contribution c : contributions) {

            if (c.getUserId().equals(userId)) {

                result.add(c);
            }
        }

        return result;
    }


    public void closeCampaign(String campaignId) {

        try {

            Campaign campaign =
                    findCampaign(campaignId);

            campaign.setActive(false);

            System.out.println(
                    "Campaign closed successfully.");

        } catch (CampaignNotFoundException e) {

            System.out.println(e.getMessage());
        }
    }


    public String generateCampaignSummary(
            String campaignId) {

        try {

            Campaign campaign =
                    findCampaign(campaignId);

            double goal =
                    campaign.getGoalAmount();

            double collected =
                    campaign.getCollectedAmount();

            double percentage = 0;

            if (goal > 0) {
                percentage =
                        (collected / goal) * 100;
            }

            HashSet<String> contributors =
                    new HashSet<String>();

            for (Contribution c : contributions) {

                if (c.getCampaignId()
                        .equals(campaignId)) {

                    contributors.add(
                            c.getUserId());
                }
            }

            return "Campaign ID : "
                    + campaign.getCampaignId()
                    + "\nTitle : "
                    + campaign.getTitle()
                    + "\nGoal Amount : "
                    + goal
                    + "\nCollected Amount : "
                    + collected
                    + "\nProgress : "
                    + percentage + "%"
                    + "\nNumber of Contributors : "
                    + contributors.size()
                    + "\nStatus : "
                    + (campaign.getActive()
                    ? "Active"
                    : "Closed");

        } catch (CampaignNotFoundException e) {

            return e.getMessage();
        }
    }
}