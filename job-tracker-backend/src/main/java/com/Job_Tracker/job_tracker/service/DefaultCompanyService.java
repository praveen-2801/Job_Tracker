package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.entity.Company;
import com.Job_Tracker.job_tracker.entity.User;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DefaultCompanyService {

    private record Seed(String name, String website) {}

    // Edit this list to change the starter companies. Adding to it is safe: the next restart
    // gives every user the new entries. Nothing is ever removed.
    private static final List<Seed> DEFAULTS = List.of(
            new Seed("Accenture", "https://www.accenture.com"),
            new Seed("Adobe", "https://www.adobe.com"),
            new Seed("Airbnb", "https://www.airbnb.com"),
            new Seed("Amazon", "https://www.amazon.com"),
            new Seed("Apple", "https://www.apple.com"),
            new Seed("Atlassian", "https://www.atlassian.com"),
            new Seed("Capgemini", "https://www.capgemini.com"),
            new Seed("Cisco", "https://www.cisco.com"),
            new Seed("Cognizant", "https://www.cognizant.com"),
            new Seed("Dell Technologies", "https://www.dell.com"),
            new Seed("Deloitte", "https://www.deloitte.com"),
            new Seed("EY", "https://www.ey.com"),
            new Seed("Flipkart", "https://www.flipkart.com"),
            new Seed("Freshworks", "https://www.freshworks.com"),
            new Seed("GitHub", "https://github.com"),
            new Seed("Goldman Sachs", "https://www.goldmansachs.com"),
            new Seed("Google", "https://www.google.com"),
            new Seed("HCLTech", "https://www.hcltech.com"),
            new Seed("IBM", "https://www.ibm.com"),
            new Seed("Infosys", "https://www.infosys.com"),
            new Seed("Intel", "https://www.intel.com"),
            new Seed("JPMorgan Chase", "https://www.jpmorganchase.com"),
            new Seed("KPMG", "https://kpmg.com"),
            new Seed("LinkedIn", "https://www.linkedin.com"),
            new Seed("Meta", "https://about.meta.com"),
            new Seed("Microsoft", "https://www.microsoft.com"),
            new Seed("Morgan Stanley", "https://www.morganstanley.com"),
            new Seed("Netflix", "https://www.netflix.com"),
            new Seed("NVIDIA", "https://www.nvidia.com"),
            new Seed("Oracle", "https://www.oracle.com"),
            new Seed("PayPal", "https://www.paypal.com"),
            new Seed("PwC", "https://www.pwc.com"),
            new Seed("Qualcomm", "https://www.qualcomm.com"),
            new Seed("Salesforce", "https://www.salesforce.com"),
            new Seed("SAP", "https://www.sap.com"),
            new Seed("ServiceNow", "https://www.servicenow.com"),
            new Seed("Spotify", "https://www.spotify.com"),
            new Seed("Stripe", "https://stripe.com"),
            new Seed("Swiggy", "https://www.swiggy.com"),
            new Seed("Tata Consultancy Services", "https://www.tcs.com"),
            new Seed("Tech Mahindra", "https://www.techmahindra.com"),
            new Seed("Tesla", "https://www.tesla.com"),
            new Seed("Uber", "https://www.uber.com"),
            new Seed("Walmart", "https://www.walmart.com"),
            new Seed("Wipro", "https://www.wipro.com"),
            new Seed("Zoho", "https://www.zoho.com"),
            new Seed("Zomato", "https://www.zomato.com")
    );

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    /** Adds every starter company this user doesn't already have (matched by name, ignoring case). */
    @Transactional
    public void ensureDefaultsFor(User user) {
        Set<String> existing = companyRepository.findByUserUsername(user.getUsername()).stream()
                .map(company -> company.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<Company> toAdd = DEFAULTS.stream()
                .filter(seed -> !existing.contains(seed.name().toLowerCase(Locale.ROOT)))
                .map(seed -> {
                    Company company = new Company();
                    company.setUser(user);
                    company.setName(seed.name());
                    company.setWebsite(seed.website());
                    return company;
                })
                .toList();

        if (!toAdd.isEmpty()) {
            companyRepository.saveAll(toAdd);
        }
    }

    /** Used at startup so existing accounts get the starter list too. */
    @Transactional
    public void ensureDefaultsForAllUsers() {
        userRepository.findAll().forEach(this::ensureDefaultsFor);
    }
}