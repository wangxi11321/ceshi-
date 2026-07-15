import { create } from 'zustand';
import { RecordType } from '../types';
import type { Patient, KeyInfo } from '../types';

// 患者信息状态接口
interface PatientState {
  patients: Patient[];
  currentPatient: Patient | null;
  setPatients: (patients: Patient[]) => void;
  setCurrentPatient: (patient: Patient | null) => void;
  clearCurrentPatient: () => void;
}

// 文书生成状态接口
interface DocumentState {
  isGenerating: boolean;
  generatedContent: string;
  currentRecordType: RecordType;
  clinicalInfo: string;
  keyInfo: KeyInfo | null;
  setIsGenerating: (isGenerating: boolean) => void;
  setGeneratedContent: (content: string) => void;
  appendGeneratedContent: (content: string) => void;
  setCurrentRecordType: (type: RecordType) => void;
  setClinicalInfo: (info: string) => void;
  setKeyInfo: (info: KeyInfo | null) => void;
  resetDocumentState: () => void;
}

// 组合状态接口
interface AppState extends PatientState, DocumentState {}

// 创建状态管理store
export const useAppStore = create<AppState>((set) => ({
  // 患者信息状态
  patients: [],
  currentPatient: null,
  setPatients: (patients) => set({ patients }),
  setCurrentPatient: (patient) => set({ currentPatient: patient }),
  clearCurrentPatient: () => set({ currentPatient: null }),

  // 文书生成状态
  isGenerating: false,
  generatedContent: '',
  currentRecordType: RecordType.DISCHARGE,
  clinicalInfo: '',
  keyInfo: null,
  setIsGenerating: (isGenerating) => set({ isGenerating }),
  setGeneratedContent: (content) => set({ generatedContent: content }),
  appendGeneratedContent: (content) => set((state) => ({
    generatedContent: state.generatedContent + content
  })),
  setCurrentRecordType: (type) => set({ currentRecordType: type }),
  setClinicalInfo: (info) => set({ clinicalInfo: info }),
  setKeyInfo: (info) => set({ keyInfo: info }),
  resetDocumentState: () => set({
    isGenerating: false,
    generatedContent: '',
    clinicalInfo: '',
    keyInfo: null
  }),
}));

// 导出各个状态的选择器
export const usePatientStore = (() => {
  const store = useAppStore;
  return {
    patients: () => store((state) => state.patients),
    currentPatient: () => store((state) => state.currentPatient),
    setPatients: (patients: Patient[]) => store.getState().setPatients(patients),
    setCurrentPatient: (patient: Patient | null) => store.getState().setCurrentPatient(patient),
    clearCurrentPatient: () => store.getState().clearCurrentPatient(),
  };
})();

export const useDocumentStore = (() => {
  const store = useAppStore;
  return {
    isGenerating: () => store((state) => state.isGenerating),
    generatedContent: () => store((state) => state.generatedContent),
    currentRecordType: () => store((state) => state.currentRecordType),
    clinicalInfo: () => store((state) => state.clinicalInfo),
    keyInfo: () => store((state) => state.keyInfo),
    setIsGenerating: (isGenerating: boolean) => store.getState().setIsGenerating(isGenerating),
    setGeneratedContent: (content: string) => store.getState().setGeneratedContent(content),
    appendGeneratedContent: (content: string) => store.getState().appendGeneratedContent(content),
    setCurrentRecordType: (type: RecordType) => store.getState().setCurrentRecordType(type),
    setClinicalInfo: (info: string) => store.getState().setClinicalInfo(info),
    setKeyInfo: (info: KeyInfo | null) => store.getState().setKeyInfo(info),
    resetDocumentState: () => store.getState().resetDocumentState(),
  };
})();
