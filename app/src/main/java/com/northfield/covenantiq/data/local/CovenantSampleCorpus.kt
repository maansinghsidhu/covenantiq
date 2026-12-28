package com.northfield.covenantiq.data.local

import com.northfield.covenantiq.domain.model.ComplianceCaseType
import com.northfield.covenantiq.domain.model.RuleCategory
import java.time.LocalDate

object CovenantSampleCorpus {

    const val DEFAULT_PROPERTY_ID = "prop-oakridge"

    fun properties(): List<PropertyBinderEntity> = listOf(
        PropertyBinderEntity(
            id = DEFAULT_PROPERTY_ID,
            name = "Oakridge Commons HOA",
            cityState = "Austin, TX",
            documentCount = 3,
            strMinDays = 30,
            petLimit = "2 pets, 65 lb max",
            evReadyFlag = true,
            maxDailyFineUsd = 50,
        ),
        PropertyBinderEntity(
            id = "prop-cedarcrest",
            name = "Cedar Crest Estates",
            cityState = "Raleigh, NC",
            documentCount = 2,
            strMinDays = 180,
            petLimit = "3 domestic pets",
            evReadyFlag = true,
            maxDailyFineUsd = 100,
        ),
        PropertyBinderEntity(
            id = "prop-harborview",
            name = "Harborview Townhomes",
            cityState = "San Diego, CA",
            documentCount = 2,
            strMinDays = 30,
            petLimit = "2 pets, 45 lb max",
            evReadyFlag = true,
            maxDailyFineUsd = 75,
        ),
    )

    fun sections(): List<CcrSectionEntity> =
        oakridgeCoreSections() + oakridgeArcAndFineSections() + regionalPropertySections()

    private fun oakridgeCoreSections(): List<CcrSectionEntity> = listOf(
        CcrSectionEntity(
            id = "sec-oak-402",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§4.02",
            title = "Commercial Vehicles, RVs & Overnight Driveway Parking",
            categoryKey = RuleCategory.PARKING.key,
            bodyText = "No commercial vehicle exceeding 1-ton capacity, recreational vehicle, boat, or " +
                "trailer may be parked on any Lot driveway or private street for more than forty-eight (48) " +
                "consecutive hours without written temporary loading clearance from the Managing Agent.",
            plainEnglishTag = "48h max for trailers/RVs; standard passenger vans allowed",
            statutoryNote = "Check municipal street parking jurisdiction on public dedicated roads.",
            pageNumber = 18,
            homeownerNote = "",
            isBookmarked = true,
        ),
        CcrSectionEntity(
            id = "sec-oak-405",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§4.05",
            title = "Guest Parking Passes & Garage Capacity",
            categoryKey = RuleCategory.PARKING.key,
            bodyText = "Guest vehicles occupying common visitor stalls for longer than 72 hours in any " +
                "7-day period must display a resident guest pass issued through the community portal.",
            plainEnglishTag = "Visitor stalls require pass after 72 hours",
            statutoryNote = "",
            pageNumber = 20,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-oak-501",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§5.01",
            title = "Household Pets, Weight Ceiling & Common Area Leashes",
            categoryKey = RuleCategory.PETS.key,
            bodyText = "Owners may keep up to two (2) domesticated dogs or cats per Lot, provided no " +
                "single dog exceeds sixty-five (65) pounds at maturity. All pets outside enclosed rear " +
                "yards must be restrained on a physical leash no longer than six (6) feet.",
            plainEnglishTag = "Max 2 dogs/cats (65 lb cap), 6-ft leash in common areas",
            statutoryNote = "Assistance & service animals are exempt from weight/count caps under FHA.",
            pageNumber = 24,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-oak-604",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§6.04",
            title = "Minimum Lease Term & Short-Term Rental Prohibition",
            categoryKey = RuleCategory.RENTALS.key,
            bodyText = "No Lot or Dwelling may be leased for transient or hotel purposes, nor for an " +
                "initial term of less than thirty (30) consecutive days. Written lease registration must " +
                "be filed with the Board within 10 days of occupancy.",
            plainEnglishTag = "30-day minimum lease; Airbnb/VRBO under 30d prohibited",
            statutoryNote = "Verify local municipal STR registration rules and grandfathering clauses.",
            pageNumber = 31,
            homeownerNote = "",
            isBookmarked = true,
        ),
        CcrSectionEntity(
            id = "sec-oak-702",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§7.02",
            title = "Rooftop Solar Collectors & Flush-Mount Conduit Rules",
            categoryKey = RuleCategory.SOLAR_EV.key,
            bodyText = "Architectural Review Committee approval is required for placement aesthetics, " +
                "provided no guideline may prohibit solar energy devices or increase installation cost by " +
                "more than 10% or decrease system efficiency by more than 10%.",
            plainEnglishTag = "Solar allowed; HOA cannot add >10% cost or cut >10% output",
            statutoryNote = "Protected by state Solar Rights statutes — unreasonable denial is void.",
            pageNumber = 37,
            homeownerNote = "",
            isBookmarked = false,
        ),
    )

    private fun oakridgeArcAndFineSections(): List<CcrSectionEntity> = listOf(
        CcrSectionEntity(
            id = "sec-oak-708",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§7.08",
            title = "Level-2 Electric Vehicle (EV) Charger & Garage Conduit",
            categoryKey = RuleCategory.SOLAR_EV.key,
            bodyText = "Owners may install a Level-2 EV charging station inside an enclosed garage upon " +
                "submitting a standard electrical permit notice. Exterior-wall mounted chargers require " +
                "painted conduit matching primary siding.",
            plainEnglishTag = "Garage EV charger permitted with permit notice",
            statutoryNote = "Right-to-Charge statutes bar unreasonable delays on interior EVSE.",
            pageNumber = 39,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-oak-801",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§8.01",
            title = "Exterior Paint Palette, Perimeter Fences & Shed Heights",
            categoryKey = RuleCategory.ARC.key,
            bodyText = "Any exterior modification, including repainting beyond the approved Heritage " +
                "Earth & Sage palette, replacing cedar fencing above 6 feet, or installing detached sheds " +
                "exceeding 8 feet in ridge height requires prior written ARC approval.",
            plainEnglishTag = "6-ft cedar fence & non-palette paint require ARC filing",
            statutoryNote = "",
            pageNumber = 44,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-oak-805",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§8.05",
            title = "ARC 45-Day Review Clock & Deemed-Approved Provision",
            categoryKey = RuleCategory.ARC.key,
            bodyText = "The Architectural Review Committee shall issue a written decision within " +
                "forty-five (45) calendar days after receiving a complete application with site plan and " +
                "material swatches. Failure to respond within 45 days constitutes automatic approval.",
            plainEnglishTag = "Board silence for 45 days = automatic ARC approval",
            statutoryNote = "Send ARC application via certified mail or email with read receipt to lock Day 0.",
            pageNumber = 47,
            homeownerNote = "",
            isBookmarked = true,
        ),
        CcrSectionEntity(
            id = "sec-oak-903",
            propertyId = DEFAULT_PROPERTY_ID,
            sectionCode = "§9.03",
            title = "Violation Notice, 14-Day Cure Window & Fine Schedule",
            categoryKey = RuleCategory.FINES.key,
            bodyText = "Before any monetary fine may be levied, the Association must deliver written " +
                "notice specifying the cited CC&R section, a minimum fourteen (14) day cure window, and " +
                "notice of right to a Board hearing. Uncured violations accrue $25/day for Days 15–30 " +
                "and $50/day thereafter, capped at $1,000 per occurrence.",
            plainEnglishTag = "14-day cure window + hearing required before $50/day fines",
            statutoryNote = "Fines assessed without prior written hearing notice are challengeable.",
            pageNumber = 53,
            homeownerNote = "",
            isBookmarked = false,
        ),
    )

    private fun regionalPropertySections(): List<CcrSectionEntity> = listOf(
        CcrSectionEntity(
            id = "sec-cedar-401",
            propertyId = "prop-cedarcrest",
            sectionCode = "§4.01",
            title = "Garage & Driveway Overnight Vehicle Rules",
            categoryKey = RuleCategory.PARKING.key,
            bodyText = "All passenger vehicles must fit inside the garage or paved driveway apron. Street " +
                "parking between 1:00 AM and 5:00 AM is prohibited unless a 7-day guest waiver is logged.",
            plainEnglishTag = "No overnight street parking 1AM–5AM without waiver",
            statutoryNote = "",
            pageNumber = 12,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-cedar-602",
            propertyId = "prop-cedarcrest",
            sectionCode = "§6.02",
            title = "180-Day Minimum Lease & Rental Cap (15%)",
            categoryKey = RuleCategory.RENTALS.key,
            bodyText = "Leases must have an initial term of at least six (6) months (180 days), and " +
                "total leased homes in Cedar Crest Estates may not exceed 15% of total platted lots.",
            plainEnglishTag = "6-month min lease + 15% community rental cap",
            statutoryNote = "",
            pageNumber = 29,
            homeownerNote = "",
            isBookmarked = false,
        ),
        CcrSectionEntity(
            id = "sec-harbor-705",
            propertyId = "prop-harborview",
            sectionCode = "§7.05",
            title = "Townhome EV Charging & Dedicated Meter Sub-Panel",
            categoryKey = RuleCategory.SOLAR_EV.key,
            bodyText = "Owners in assigned carport or garage bays may install EV charging hardware at " +
                "owner expense provided load-sharing hardware prevents exceeding the shared panel rating.",
            plainEnglishTag = "EV charging permitted in assigned bay with load-sharing",
            statutoryNote = "California Civil Code §4745 voids unreasonable EV bans.",
            pageNumber = 41,
            homeownerNote = "",
            isBookmarked = false,
        ),
    )

    fun cases(todayEpochDay: Long = LocalDate.now().toEpochDay()): List<ComplianceCaseEntity> = listOf(
        ComplianceCaseEntity(
            id = "case-oak-fence",
            propertyId = DEFAULT_PROPERTY_ID,
            title = "Side-Yard Cedar Fence Stain Notice",
            citedSection = "§8.01 / §9.03",
            caseType = ComplianceCaseType.VIOLATION_CURE.name,
            startEpochDay = todayEpochDay - 4L,
            cureWindowDays = 14,
            hearingDayOffset = 18,
            dailyFineUsd = 50,
            maxFineUsd = 1000,
            notes = "Notice claimed stain color did not match Heritage Sage palette; " +
                "preparing photo proof of approved stain batch.",
        ),
        ComplianceCaseEntity(
            id = "case-oak-arc-solar",
            propertyId = DEFAULT_PROPERTY_ID,
            title = "Rooftop Solar + EV Conduit ARC Filing",
            citedSection = "§7.02 / §8.05",
            caseType = ComplianceCaseType.ARC_REVIEW.name,
            startEpochDay = todayEpochDay - 19L,
            cureWindowDays = 45,
            hearingDayOffset = 30,
            dailyFineUsd = 0,
            maxFineUsd = 0,
            notes = "Submitted complete site diagram & flush black rail spec via certified email; " +
                "tracking 45-day deemed-approved clock.",
        ),
    )

    fun checklistSteps(): List<ChecklistStepEntity> = listOf(
        ChecklistStepEntity(
            id = "step-1",
            caseId = "case-oak-fence",
            label = "Photograph existing fence & stain can batch label with timestamp",
            isDone = true,
            sortOrder = 1,
        ),
        ChecklistStepEntity(
            id = "step-2",
            caseId = "case-oak-fence",
            label = "Cross-check §8.01 Heritage Earth & Sage color swatch table",
            isDone = true,
            sortOrder = 2,
        ),
        ChecklistStepEntity(
            id = "step-3",
            caseId = "case-oak-fence",
            label = "Request written hearing date under §9.03 before Day 14 cure closes",
            isDone = false,
            sortOrder = 3,
        ),
        ChecklistStepEntity(
            id = "step-4",
            caseId = "case-oak-fence",
            label = "Send polite written cure/variance response with cited CC&R excerpt",
            isDone = false,
            sortOrder = 4,
        ),
        ChecklistStepEntity(
            id = "step-arc-1",
            caseId = "case-oak-arc-solar",
            label = "Archive delivery receipt locking ARC Day 0 for §8.05 45-day clock",
            isDone = true,
            sortOrder = 1,
        ),
        ChecklistStepEntity(
            id = "step-arc-2",
            caseId = "case-oak-arc-solar",
            label = "Confirm conduit color matches exterior siding per §7.02 / §7.08",
            isDone = false,
            sortOrder = 2,
        ),
        ChecklistStepEntity(
            id = "step-arc-3",
            caseId = "case-oak-arc-solar",
            label = "Export ARC Evidence Packet PDF if Board fails to reply by Day 45",
            isDone = false,
            sortOrder = 3,
        ),
    )
}
