//
// Copyright (C) 2025 The Android Open Source Project
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
//

#include "nfa_ee_act.cc"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "mock_gki_utils.h"
#include "nfa_ee_int.h"

class NfaEeActTest : public ::testing::Test {
  void SetUp() override {}
  void TearDown() override {}
};

// Tests for add_route_tech_proto_tlv
TEST_F(NfaEeActTest, AddTechRoute) {
  uint8_t* p_buffer = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);
  add_route_tech_proto_tlv(&p_buffer, NFC_ROUTE_TAG_TECH, NFC_DH_ID,
                           NCI_ROUTE_PWR_STATE_ON, NFC_RF_TECHNOLOGY_B);
  EXPECT_EQ(p_buffer[0], NFC_ROUTE_TAG_TECH);
  EXPECT_EQ(p_buffer[2], NFC_DH_ID);
  EXPECT_EQ(p_buffer[3], NCI_ROUTE_PWR_STATE_ON);
  EXPECT_EQ(p_buffer[4], NFC_RF_TECHNOLOGY_B);
  free(p_buffer);
}

// Tests for add_route_aid_tlv
TEST_F(NfaEeActTest, AddAidRoute) {
  uint8_t* p_buffer = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);
  uint8_t aid[] = {0x02, 0x04, 0xFF, 0xFF, 0xFF, 0xFF};
  add_route_aid_tlv(&p_buffer, aid, NFC_DH_ID, NCI_ROUTE_PWR_STATE_ON,
                    NFC_ROUTE_TAG_AID);
  EXPECT_EQ(p_buffer[0], NFC_ROUTE_TAG_AID);
  EXPECT_EQ(p_buffer[1], 0x04);
  EXPECT_EQ(p_buffer[2], NFC_DH_ID);
  EXPECT_EQ(p_buffer[3], NCI_ROUTE_PWR_STATE_ON);
  free(p_buffer);
}

// Tests for add_route_sys_code_tlv
TEST_F(NfaEeActTest, AddSystemCodeRoute) {
  uint8_t* p_buffer = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);
  uint8_t syscode[] = {0xFE, 0xFE};
  add_route_sys_code_tlv(&p_buffer, syscode, NFC_DH_ID, NCI_ROUTE_PWR_STATE_ON);
  EXPECT_EQ(p_buffer[2], NFC_DH_ID);
  EXPECT_EQ(p_buffer[3], NCI_ROUTE_PWR_STATE_ON);
  free(p_buffer);
}

// Tests for nfa_ee_trace_aid
TEST_F(NfaEeActTest, NfaEeTraceAid) {
  uint8_t aid[] = {0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF,
                   0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF};
  nfa_ee_trace_aid("nfa_ee_api_add_aid", NFC_DH_ID, sizeof(aid), aid);
}

// Tests for nfa_ee_update_route_size
TEST_F(NfaEeActTest, NfaEeUpdateRouteSizeEmpty) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_update_route_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_mask_proto, 0);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_mask_tech, 0);
}

TEST_F(NfaEeActTest, NfaEeUpdateRouteSizeOneTechEntryOneProtoEntry) {
  nfc_cb.nci_version = NCI_VERSION_2_0;
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.ecb[0].tech_switch_on = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_battery_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off_lock = NFA_TECHNOLOGY_MASK_A;

  nfa_ee_cb.ecb[0].proto_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;

  nfa_ee_update_route_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_mask_proto, 5);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_mask_tech, 5);
}

// Tests for nfa_ee_update_route_aid_size
TEST_F(NfaEeActTest, NfaEeUpdateRouteAidSizeEmpty) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_update_route_aid_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_aid, 0);
}

TEST_F(NfaEeActTest, NfaEeUpdateRouteAidSizeOneEntry) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  uint8_t aid[] = {0x02, 0x04, 0xFF, 0xFF, 0xFF, 0xFF};
  int max_aid_entries = 2;
  nfa_ee_cb.ecb[0].aid_len = (uint8_t*)malloc(max_aid_entries);
  nfa_ee_cb.ecb[0].aid_rt_info = (uint8_t*)malloc(max_aid_entries);
  nfa_ee_cb.ecb[0].aid_cfg = (uint8_t*)malloc(sizeof(aid));
  memset(nfa_ee_cb.ecb[0].aid_len, 0, max_aid_entries);
  memset(nfa_ee_cb.ecb[0].aid_rt_info, 0, max_aid_entries);
  memset(nfa_ee_cb.ecb[0].aid_cfg, 0, sizeof(aid));

  nfa_ee_cb.ecb[0].aid_entries = 1;
  nfa_ee_cb.ecb[0].aid_rt_info[0] = NFA_EE_AE_ROUTE;
  nfa_ee_cb.ecb[0].aid_len[0] = 4;

  nfa_ee_cb.ecb[0].aid_cfg[0] = 0x02;
  nfa_ee_cb.ecb[0].aid_cfg[1] = 0x04;

  nfa_ee_update_route_aid_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_aid, 8);
}

// Tests for nfa_ee_update_route_sys_code_size
TEST_F(NfaEeActTest, NfaEeUpdateRouteSyscodeSizeEmpty) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_update_route_sys_code_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_sys_code, 0);
}

TEST_F(NfaEeActTest, NfaEeUpdateRouteSyscodeSizeOneEntry) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.ecb[0].sys_code_cfg_entries = 1;
  nfa_ee_cb.ecb[0].sys_code_rt_loc_vs_info[0] = NFA_EE_AE_ROUTE;
  nfa_ee_update_route_sys_code_size(&nfa_ee_cb.ecb[0]);
  EXPECT_EQ(nfa_ee_cb.ecb[0].size_sys_code, 6);
}

// Tests for nfa_ee_total_lmrt_size
TEST_F(NfaEeActTest, NfaEeTotalLmrtSizeEmpty) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  uint16_t size = nfa_ee_total_lmrt_size();
  EXPECT_EQ(size, 0);
}

TEST_F(NfaEeActTest, NfaEeTotalLmrtSizeHost) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.cur_ee = 0;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_mask_proto = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_mask_tech = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_aid = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_sys_code = 10;
  uint16_t size = nfa_ee_total_lmrt_size();
  EXPECT_EQ(size, 40);
}

TEST_F(NfaEeActTest, NfaEeTotalLmrtSizeHostAndOneEe) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.cur_ee = 1;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_mask_proto = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_mask_tech = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_aid = 10;
  nfa_ee_cb.ecb[NFA_EE_CB_4_DH].size_sys_code = 10;

  nfa_ee_cb.ecb[0].ee_status = NFC_NFCEE_STATUS_ACTIVE;
  nfa_ee_cb.ecb[0].size_mask_proto = 15;
  nfa_ee_cb.ecb[0].size_mask_tech = 15;
  nfa_ee_cb.ecb[0].size_aid = 15;
  nfa_ee_cb.ecb[0].size_sys_code = 15;
  uint16_t size = nfa_ee_total_lmrt_size();
  EXPECT_EQ(size, 100);
}

// Tests for nfa_ee_add_tech_route_to_ecb
TEST_F(NfaEeActTest, NfaEeAddTechRouteOneTlv) {
  nfc_cb.nci_version = NCI_VERSION_2_0;
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));

  nfa_ee_cb.ecb[0].tech_switch_on = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_battery_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].nfcee_id = 0x10;
  int cur_offset = 0;
  uint8_t num_tlv = 0;
  uint8_t* p_buffer = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);
  uint8_t* p = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);

  nfa_ee_add_tech_route_to_ecb(&nfa_ee_cb.ecb[0], p_buffer, p, &num_tlv,
                               &cur_offset);
  EXPECT_EQ(num_tlv, 1);
  free(p_buffer);
  free(p);
}

// Tests for nfa_ee_add_proto_route_to_ecb
TEST_F(NfaEeActTest, NfaEeAddProtoRouteOneTlv) {
  nfc_cb.nci_version = NCI_VERSION_2_0;
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));

  nfa_ee_cb.ecb[0].proto_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].nfcee_id = 0x10;
  int cur_offset = 0;
  uint8_t num_tlv = 0;
  uint8_t* p_buffer = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);
  uint8_t* p = (uint8_t*)malloc(NFA_EE_ROUT_BUF_SIZE);

  nfa_ee_add_proto_route_to_ecb(&nfa_ee_cb.ecb[0], p_buffer, p, &num_tlv,
                                &cur_offset);
  EXPECT_EQ(num_tlv, 1);
  free(p_buffer);
  free(p);
}

// Tests for nfa_ee_add_aid_route_to_ecb
TEST_F(NfaEeActTest, NfaEeAddAidRouteOneTlv) {
  // TODO
}

// Tests for nfa_ee_add_sys_code_route_to_ecb
TEST_F(NfaEeActTest, NfaEeAddSyscodeRouteOneTlv) {
  // TODO
}

// Tests for nfa_ee_conn_cback
TEST_F(NfaEeActTest, NfaEeConnCback) {
  tNFC_CONN* p_data = (tNFC_CONN*)malloc(sizeof(tNFC_CONN));
  nfa_ee_conn_cback(0x1, NFC_DATA_CEVT, p_data);
}

// Tests for nfa_ee_find_max_aid_cfg_len
TEST_F(NfaEeActTest, FindMaxAidCfgLen) {
  memset(&nfc_cb, 0, sizeof(nfc_cb));
  nfc_cb.max_ce_table = NFA_EE_MAX_PROTO_TECH_EXT_ROUTE_LEN + 1;
  ASSERT_GE(nfa_ee_find_max_aid_cfg_len(), 0);
}

TEST_F(NfaEeActTest, FindMaxAidCfgLenFull) {
  nfc_cb.max_ce_table = NFA_EE_MAX_PROTO_TECH_EXT_ROUTE_LEN;
  EXPECT_EQ(nfa_ee_find_max_aid_cfg_len(), 0);
}

// Tests for nfa_ee_find_total_aid_len
TEST_F(NfaEeActTest, NfaEeFindTotalAidLen) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  int max_aid_entries = 2;
  nfa_ee_cb.ecb[0].aid_len = (uint8_t*)malloc(max_aid_entries);
  memset(nfa_ee_cb.ecb[0].aid_len, 0, max_aid_entries);

  nfa_ee_cb.ecb[0].aid_entries = 2;
  nfa_ee_cb.ecb[0].aid_len[0] = 10;
  nfa_ee_cb.ecb[0].aid_len[1] = 20;
  int len = nfa_ee_find_total_aid_len(&nfa_ee_cb.ecb[0], 0);
  EXPECT_EQ(len, 30);
  len = nfa_ee_find_total_aid_len(&nfa_ee_cb.ecb[0], 1);
  EXPECT_EQ(len, 20);
}

// Tests for nfa_ee_find_total_sys_code_len
TEST_F(NfaEeActTest, NfaEeFindTotalSyscodeLen) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.ecb[0].sys_code_cfg_entries = 3;

  int len = nfa_ee_find_total_sys_code_len(&nfa_ee_cb.ecb[0], 0);
  EXPECT_EQ(len, 6);
  len = nfa_ee_find_total_sys_code_len(&nfa_ee_cb.ecb[0], 1);
  EXPECT_EQ(len, 4);
}

// Tests for nfa_all_ee_find_total_sys_code_len
TEST_F(NfaEeActTest, NfaEeFindAllEeTotalSyscodeLen) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.ecb[0].sys_code_cfg_entries = 1;
  nfa_ee_cb.ecb[1].sys_code_cfg_entries = 3;

  int len = nfa_all_ee_find_total_sys_code_len();
  EXPECT_EQ(len, 8);
}

// Tests for nfa_ee_find_aid_offset
TEST_F(NfaEeActTest, NfaEeFindAidOffset) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.cur_ee = 1;

  uint8_t aid[] = {0x02, 0x04, 0x01, 0x02, 0x03, 0x04};
  int max_aid_entries = 2;
  nfa_ee_cb.ecb[0].aid_len = (uint8_t*)malloc(max_aid_entries);
  nfa_ee_cb.ecb[0].aid_rt_info = (uint8_t*)malloc(max_aid_entries);
  nfa_ee_cb.ecb[0].aid_cfg = (uint8_t*)malloc(sizeof(aid));
  memset(nfa_ee_cb.ecb[0].aid_len, 0, max_aid_entries);
  memset(nfa_ee_cb.ecb[0].aid_rt_info, 0, max_aid_entries);
  memset(nfa_ee_cb.ecb[0].aid_cfg, 0, sizeof(aid));

  nfa_ee_cb.ecb[0].aid_entries = 1;
  nfa_ee_cb.ecb[0].aid_len[0] = 4;

  nfa_ee_cb.ecb[0].aid_cfg[0] = 0x02;
  nfa_ee_cb.ecb[0].aid_cfg[1] = 0x04;
  nfa_ee_cb.ecb[0].aid_cfg[2] = 0x01;
  nfa_ee_cb.ecb[0].aid_cfg[3] = 0x02;
  nfa_ee_cb.ecb[0].aid_cfg[4] = 0x03;
  nfa_ee_cb.ecb[0].aid_cfg[5] = 0x04;

  tNFA_EE_ECB* p_ecb = &nfa_ee_cb.ecb[0];
  nfa_ee_cb.ecb[0].aid_entries = 2;

  int offset = 0;
  int entry = 0;
  uint8_t check_aid[] = {0x01, 0x02, 0x03, 0x04};
  tNFA_EE_ECB* p_ecb_found =
      nfa_ee_find_aid_offset(sizeof(check_aid), check_aid, &offset, &entry);
  EXPECT_EQ(p_ecb, p_ecb_found);
}

// Tests for nfa_ee_find_sys_code_offset
TEST_F(NfaEeActTest, NfaEeFindSyscodeOffset) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_cb.ee_cfged = 0x01;
  tNFA_EE_ECB* p_ecb = &nfa_ee_cb.ecb[0];
  p_ecb->sys_code_cfg_entries = 1;
  p_ecb->sys_code_cfg[0] = 0xFE;
  p_ecb->sys_code_cfg[1] = 0xFE;

  uint16_t sys_code = 0xFEFE;
  int offset = 0;
  int entry = 0;
  tNFA_EE_ECB* p_ecb_found =
      nfa_ee_find_sys_code_offset(sys_code, &offset, &entry);
  EXPECT_EQ(p_ecb, p_ecb_found);
}

// Tests for nfa_ee_report_event
TEST_F(NfaEeActTest, NfaEeReportEventNullCback) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_ee_report_event(nullptr, NFA_EE_UPDATED_EVT, nullptr);
}

// Tests for nfa_ee_start_timer
TEST_F(NfaEeActTest, NfaEeStartTimerNotEnabled) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  nfa_dm_cb.flags = NFA_DM_FLAGS_DM_IS_ACTIVE;
  nfa_ee_start_timer();
}

// Tests for nfa_ee_api_discover
TEST_F(NfaEeActTest, NfaEeApiDiscover) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  tNFA_EE_CBACK* mock_callback = [](tNFA_EE_EVT /*event*/,
                                    tNFA_EE_CBACK_DATA* /*p_data*/) {};
  nfa_ee_cb.discv_timer.in_use = 1;
  nfa_ee_cb.p_ee_disc_cback = mock_callback;
  nfa_ee_api_discover(p_data);
}

// Tests for nfa_ee_api_register
TEST_F(NfaEeActTest, NfaEeApiRegister) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  tNFA_EE_CBACK* mock_callback = [](tNFA_EE_EVT /*event*/,
                                    tNFA_EE_CBACK_DATA* /*p_data*/) {};
  p_data->ee_register.p_cback = mock_callback;
  nfa_ee_cb.p_ee_disc_cback = mock_callback;
  nfa_ee_api_register(p_data);
}

// Tests for nfa_ee_api_deregister
TEST_F(NfaEeActTest, NfaEeApiDeregister) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  tNFA_EE_CBACK* mock_callback = [](tNFA_EE_EVT /*event*/,
                                    tNFA_EE_CBACK_DATA* /*p_data*/) {};
  p_data->deregister.index = 0;
  nfa_ee_api_deregister(p_data);
}

// Tests for nfa_ee_api_mode_set
TEST_F(NfaEeActTest, NfaEeApiModeSetHost) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  p_data->mode_set.mode = NCI_NUM_NFCEE_MODE;
  nfa_ee_cb.ecb[0].nfcee_id = NCI_DH_ID;
  p_data->cfg_hdr.p_cb = &nfa_ee_cb.ecb[0];
  nfa_ee_api_mode_set(p_data);
}

// Tests for nfa_ee_api_set_tech_cfg
TEST_F(NfaEeActTest, NfaEeApiSetTechCfgNoUpdate) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  p_data->set_tech.technologies_switch_on = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_switch_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_battery_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_lock = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_off_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_on = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_battery_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off_lock = NFA_TECHNOLOGY_MASK_A;
  p_data->cfg_hdr.p_cb = &nfa_ee_cb.ecb[0];
  nfa_ee_api_set_tech_cfg(p_data);
}

// Tests for nfa_ee_api_clear_tech_cfg
TEST_F(NfaEeActTest, NfaEeApiClearTechCfg) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  p_data->set_tech.technologies_switch_on = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_switch_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_battery_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_lock = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_off = NFA_TECHNOLOGY_MASK_A;
  p_data->set_tech.technologies_screen_off_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_on = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_switch_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_battery_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_lock = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off = NFA_TECHNOLOGY_MASK_A;
  nfa_ee_cb.ecb[0].tech_screen_off_lock = NFA_TECHNOLOGY_MASK_A;
  p_data->cfg_hdr.p_cb = &nfa_ee_cb.ecb[0];
  nfa_ee_api_clear_tech_cfg(p_data);
  EXPECT_EQ(nfa_ee_cb.ecb[0].tech_switch_on, 0);
}
// Tests for nfa_ee_api_set_proto_cfg
TEST_F(NfaEeActTest, NfaEeApiSetProtoCfgNoUpdate) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  p_data->set_proto.protocols_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->cfg_hdr.p_cb = &nfa_ee_cb.ecb[0];
  nfa_ee_api_set_proto_cfg(p_data);
}

// Tests for nfa_ee_api_clear_proto_cfg
TEST_F(NfaEeActTest, NfaEeApiClearProtoCfgNoUpdate) {
  memset(&nfa_ee_cb, 0, sizeof(nfa_ee_cb));
  tNFA_EE_MSG* p_data = (tNFA_EE_MSG*)malloc(sizeof(tNFA_EE_MSG));
  p_data->set_proto.protocols_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->set_proto.protocols_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_on = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_switch_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_battery_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off = NFA_PROTOCOL_MASK_ISO_DEP;
  nfa_ee_cb.ecb[0].proto_screen_off_lock = NFA_PROTOCOL_MASK_ISO_DEP;
  p_data->cfg_hdr.p_cb = &nfa_ee_cb.ecb[0];
  nfa_ee_api_clear_proto_cfg(p_data);
}
