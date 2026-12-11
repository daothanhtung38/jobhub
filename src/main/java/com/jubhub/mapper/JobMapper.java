package com.jubhub.mapper;

import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.JobManagementResponse;
import com.jubhub.model.dto.response.JobSummaryResponse;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.Job;
import org.mapstruct.BeanMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface JobMapper {
    @Mapping(source = "company.id", target = "companyId")
    @Mapping(source = "company.name", target = "companyName")
    @Mapping(source = "company.logoUrl", target = "companyLogo")
    @Mapping(source = "industry.id", target = "industryId")
    @Mapping(source = "industry.name", target = "industryName")
    @Mapping(target = "saved", ignore = true)
    JobSummaryResponse toSummaryResponse(Job job);

    @InheritConfiguration(name = "toSummaryResponse")
    @BeanMapping(builder = @org.mapstruct.Builder(disableBuilder = true))
    JobManagementResponse toManagementResponse(Job job);

    @Mapping(source = "industry.id", target = "industryId")
    @Mapping(source = "industry.name", target = "industryName")
    CompanyDetailResponse toCompanyDetailResponse(Company company);
}
