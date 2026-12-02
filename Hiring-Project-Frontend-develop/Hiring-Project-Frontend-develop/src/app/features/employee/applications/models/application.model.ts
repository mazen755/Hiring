import { ApplicationStage } from '@core/enums/application-stage.enum';
import { EmploymentType } from '@core/enums/employment-type.enum';

export interface ApplicationSummary {
  id: number;
  processId: number;
  jobId: number;
  jobTitle: string;
  currentStage: ApplicationStage;
  cvUploaded: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface AssessmentView {
  id: number;
  typeName: string;
  status: string | null;
  outcome: string | null;
  score: number | null;
  instructions: string | null;
  submission: string | null;
  scheduledAt: string | null;
  completedAt: string | null;
}

export interface InterviewView {
  id: number;
  interviewerName: string | null;
  status: string;
  outcome: string | null;
  scheduledAt: string | null;
  feedback: string | null;
  completedAt: string | null;
}

export interface HistoryView {
  id: number;
  previousStage: ApplicationStage | null;
  newStage: ApplicationStage;
  changedAt: string;
}

export interface ApplicationDetail {
  id: number;
  processId: number;
  jobId: number;
  jobTitle: string;
  jobDescription: string;
  employmentType: EmploymentType;
  location: string | null;
  currentStage: ApplicationStage;
  cvDownloadUrl: string | null;
  skills: string | null;
  referral: string | null;
  socialLinks: Record<string, string> | null;
  createdAt: string;
  updatedAt: string;
  assessments: AssessmentView[];
  interviews: InterviewView[];
  history: HistoryView[];
}

export interface CreateApplicationRequest {
  processId: number;
  skills?: string;
  referral?: string;
  socialLinks?: Record<string, string>;
}

export interface CvUploadResponse {
  downloadUrl: string;
}
