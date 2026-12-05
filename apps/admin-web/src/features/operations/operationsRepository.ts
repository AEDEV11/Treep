import type { AdminRepository } from "../../data/firebaseAdminRepository";

export const operationSections = [
  ["vehicles", "Vehicles"], ["drivers", "Drivers"], ["routes", "Routes"], ["trips", "Trips"], ["audit", "Audit history"],
] as const;

export type OperationsSection = typeof operationSections[number][0];
export type OperationsRow = {
  id: string;
  label: string;
  status: string | null;
  detail: string | null;
  kind: string | null;
  time: number | null;
};
export type OperationsPageResult = { rows: OperationsRow[]; next: string | null };

export interface OperationsRepository {
  listOperators(after: string | null): Promise<OperationsPageResult>;
  listOperatorRecords(operatorId: string, section: OperationsSection, after: string | null): Promise<OperationsPageResult>;
}

export function createOperationsRepository(repository: AdminRepository): OperationsRepository {
  return {
    listOperators: (after) => repository.call<OperationsPageResult>("listAdminOperators", { after }),
    listOperatorRecords: (operatorId, section, after) =>
      repository.call<OperationsPageResult>("listAdminOperatorRecords", { operatorId, section, after }),
  };
}
